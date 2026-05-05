FROM ubuntu:22.04

WORKDIR /srv

# Install required packages
RUN apt-get update && apt-get install -y \
    curl \
    openjdk-21-jdk \
    wget \
    tar \
    make \
    git \
    maven && \
    rm -rf /var/lib/apt/lists/*

# Copy full source repo including .git directory
COPY . /srv

# Optional: configure git user (if necessary)
RUN git config --global user.name "jhb2" && \
    git config --global user.email "luhadebjhb024@student.wethinkcode.co.za"

# Build the project inside the container
RUN mvn clean package -DskipTests

EXPOSE 5050

# Run the built jar (adjust if the jar name or path is different)
CMD ["java", "-jar", "/srv/target/robot-world-2.0.0-SNAPSHOT.jar"]
