# ===== CONFIGURATION =====
VERSION := $(shell mvn help:evaluate -Dexpression=project.version -q -DforceStdout)
RELEASE_VERSION := $(shell echo $(VERSION) | sed 's/-SNAPSHOT//')
IS_SNAPSHOT := $(findstring SNAPSHOT, $(VERSION))

OWN_SERVER_CLASS := ./src/main/java/za/co/wethinkcode/robots/server/MultiServers
REF_SERVER_JAR := ./src/main/java/libs/reference-server-0.1.0.jar

# ===== DEFAULT =====
.PHONY: all0
all: build-dev

# ===== BUILD =====
.PHONY: build-dev
build-dev:
	@echo "Building development version: $(VERSION)"
	mvn clean install -DskipTests

.PHONY: build-release
build-release:
	@echo "Building release version: $(RELEASE_VERSION)"
	mvn versions:set -DnewVersion=$(RELEASE_VERSION)
	mvn clean install -DskipTests
	mvn versions:set -DnewVersion=$(RELEASE_VERSION)-SNAPSHOT

# ===== PACKAGE =====
.PHONY: package
package:
	@echo "Packaging application..."
	mvn clean package -DskipTests

.PHONY: bump-patch bump-minor bump-major

bump-patch:
	@echo "Bumping PATCH version..."
	$(eval CURRENT := $(shell mvn help:evaluate -Dexpression=project.version -q -DforceStdout | sed 's/-SNAPSHOT//'))
	@sh -c ' \
		CURRENT="$(CURRENT)"; \
		MAJOR=$$(echo $$CURRENT | cut -d. -f1); \
		MINOR=$$(echo $$CURRENT | cut -d. -f2); \
		PATCH=$$(echo $$CURRENT | cut -d. -f3); \
		NEW_VERSION="$$MAJOR.$$MINOR.$$((PATCH + 1))-SNAPSHOT"; \
		echo "Updating to $$NEW_VERSION"; \
		mvn versions:set -DnewVersion=$$NEW_VERSION; \
	'

bump-minor:
	@echo "Bumping MINOR version..."
	$(eval CURRENT := $(shell mvn help:evaluate -Dexpression=project.version -q -DforceStdout | sed 's/-SNAPSHOT//'))
	@sh -c ' \
		CURRENT="$(CURRENT)"; \
		MAJOR=$$(echo $$CURRENT | cut -d. -f1); \
		MINOR=$$(echo $$CURRENT | cut -d. -f2); \
		NEW_VERSION="$$MAJOR.$$((MINOR + 1)).0-SNAPSHOT"; \
		echo "Updating to $$NEW_VERSION"; \
		mvn versions:set -DnewVersion=$$NEW_VERSION; \
	'

bump-major:
	@echo "Bumping MAJOR version..."
	$(eval CURRENT := $(shell mvn help:evaluate -Dexpression=project.version -q -DforceStdout | sed 's/-SNAPSHOT//'))
	@sh -c ' \
		CURRENT="$(CURRENT)"; \
		MAJOR=$$(echo $$CURRENT | cut -d. -f1); \
		NEW_VERSION="$$((MAJOR + 1)).0.0-SNAPSHOT"; \
		echo "Updating to $$NEW_VERSION"; \
		mvn versions:set -DnewVersion=$$NEW_VERSION; \
	'


# ===== RELEASE =====
.PHONY: release
release: test-own-server test-ref-server build-release package tag-release

.PHONY: tag-release
tag-release:
	@echo "Tagging release: release-$(RELEASE_VERSION)"
	git tag release-$(RELEASE_VERSION)
	git push origin release-$(RELEASE_VERSION)

# ===== CLEAN =====
.PHONY: clean
clean:
	mvn clean

.PHONY: test-ref-server
test-ref-server:
	@echo "Running 'ref-server' tests..."
	mvn clean package -DskipTests
	mvn clean test -Dtest=AcceptanceTestsSuite -DserverBinary=src/main/java/libs/reference-server-0.2.3
	$(MAKE) kill-ports

.PHONY: test-own-server
test-own-server:
	@echo "Running 'own-server' tests..."
	mvn clean package -DskipTests
	mvn test -Dtest=AcceptanceTestsSuite
	$(MAKE) kill-ports

.PHONY: kill-ports
kill-ports:
	chmod +x kill-ports.sh
	./kill-ports.sh


.PHONY: test-unittest
test-unittest:
	@echo "Running 'unit-tests'..."
	mvn clean test -Dsurefire.excludes=**/acceptancetests/**/*
	#mvn clean test -DargLine="--enable-preview" -Dsurefire.excludes=**/acceptancetests/**/*


.PHONY: run-all-test
run-all-test: test-unittest
	$(MAKE) test-ref-server

.PHONY: build-docker
build-docker:
	@echo "Building docker..."
	docker build -t robot-world:latest .

.PHONY: run-docker
run-docker:
	@echo "Running docker..."
	docker run -it gitlab.wethinkco.de:5050/aumtabajhb024/brownfields-robot-worlds-3-jhb-2:latest

.PHONY: test-database
test-database:
	mvn test -Dtest=SaveTheWorldInADatabase -DargLine="--enable-preview"
	mvn test -Dtest=ManyWorldsInterpretationOfRobotWorld -DargLine="--enable-preview"
	mvn test -Dtest=RestoreWorldInDatabase -DargLine="--enable-preview"

.PHONY: acceptance-tests
acceptance-tests:
	@echo "Running acceptance tests...Against own server"
	mvn clean package -DskipTests
	mvn test -Dtest=LaunchRobotTestsWorld1x1
	mvn test -Dtest=LaunchRobotTestsWorld2x2
	mvn test -Dtest=LookAroundTests1x1
	mvn test -Dtest=LookAroundTests2x2
	mvn test -Dtest=StateRobotTests
	mvn test -Dtest=MoveForwardTestsWorld1x1
	mvn test -Dtest=MoveForwardTestWorld2x2
