FROM tomcat:10.1-jdk17

# Full manager app lives in webapps.dist — copy it into webapps and remove the rest
RUN cp -r /usr/local/tomcat/webapps.dist/manager /usr/local/tomcat/webapps/manager && \
    rm -rf /usr/local/tomcat/webapps/ROOT \
           /usr/local/tomcat/webapps/examples \
           /usr/local/tomcat/webapps/docs \
           /usr/local/tomcat/webapps/host-manager

# Allow Tomcat Manager access from any IP (default restricts to localhost only)
COPY docker/manager-context.xml /usr/local/tomcat/webapps/manager/META-INF/context.xml

# Copy Tomcat manager credentials (tomcat / NTUadmin)
COPY docker/tomcat-users.xml /usr/local/tomcat/conf/tomcat-users.xml

# Deploy application as ROOT
COPY target/meetup-booking.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
