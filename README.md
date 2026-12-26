# Wayfarer Travels
Java 17 servlets on Tomcat 10.1 with MySQL 8.4, deployed with Docker Swarm.

Manual run (on the swarm manager):

    mvn clean package
    cp target/travel.war Docker-app/
    docker build -t rishika148/automation:app Docker-app
    docker build -t rishika148/automation:db Docker-db
    docker login
    docker push rishika148/automation:app
    docker push rishika148/automation:db
    docker stack deploy --with-registry-auth -c compose.yml travel

Open http://MANAGER_IP:8080. The passwords in compose.yml are learning defaults only.
