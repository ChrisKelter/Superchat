# Use gradle base image
FROM gradle:6.0-jdk8

# Copy project files
COPY . /usr/superchat

# Set root of app as workdir
WORKDIR /usr/superchat

ENTRYPOINT ["gradle", "bootRun"]
