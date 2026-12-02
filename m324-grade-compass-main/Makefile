
.PHONY: test clean coverage linting

SONAR_HOST_URL ?= http://host.docker.internal:9000

test:
	cd backend && mvnw.cmd test

clean:
	powershell -NoProfile -Command "Remove-Item -Recurse -Force backend/target -ErrorAction SilentlyContinue"

coverage:
	cd backend && mvnw.cmd test

linting: coverage
	docker run --rm \
		-e SONAR_HOST_URL=$(SONAR_HOST_URL) \
		-e SONAR_TOKEN \
		-v "$(CURDIR):/usr/src" \
		sonarsource/sonar-scanner-cli

coverage:
	mvn -f backend/pom.xml test
	mvn -f backend/pom.xml dependency:copy-dependencies -DoutputDirectory=target/dependency
	cd frontend && npx ng test --no-watch --coverage --coverage-reporters lcovonly

docker:
	docker build -t grade-compass-backend:latest ./backend

docker-clean:
	-docker rm -f grade-compass-backend
	-docker compose -f backend/compose.yaml down
	-docker image rm -f grade-compass-backend:latest