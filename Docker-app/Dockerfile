FROM tomcat:10.1-jre17-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
# travel.war is copied into this folder after "mvn clean package"
COPY travel.war /usr/local/tomcat/webapps/ROOT.war
RUN useradd -r app && chown -R app /usr/local/tomcat
USER app
EXPOSE 8080
CMD ["catalina.sh", "run"]
