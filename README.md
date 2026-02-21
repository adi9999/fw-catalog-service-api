# fw-catalog-service-api
Flywheel Catalog Service API Project

To run this service locally, the following steps are required,

1. Add the following to the settings.xml file in your local .m2 directory,

    ```
      <servers>
        <server>
          <username>${env.ARTIFACTORY_USERNAME}</username>
          <password>${env.ARTIFACTORY_PASSWORD}</password>
          <id>central</id>
        </server>
        <server>
          <username>${env.ARTIFACTORY_USERNAME}</username>
          <password>${env.ARTIFACTORY_PASSWORD}</password>
          <id>snapshots</id>
        </server>
      </servers>
    ```


2. Run <a href="https://github.com/flywheel-digital/fw-configuration-service-api">fw-configuration-service-api</a> locally
3. Run <a href="https://github.com/flywheel-digital/fw-registry-service-api">fw-registry-service-api</a> locally
4. Make sure that these environment variables are defined,
    * ARTIFACTORY_USERNAME
    * ARTIFACTORY_PASSWORD
    * FW__REDIS_ENDPOINT
    * FW__REDIS_PORT
    * FW__REDIS_USERNAME
    * FW__REDIS_PASSWORD

To define these environment variables once and for all, you can choose to save them in .bash_profile when using bash or .zshrc when using zsh as shown below,

Important to wrap the password in single quotes since there can be special characters in the password.

```
echo "export ARTIFACTORY_USERNAME=the-user-name" >> ~/.bash_profile
echo "export ARTIFACTORY_PASSWORD='the-password'" >> ~/.bash_profile
echo "export FW__REDIS_ENDPOINT=the-host-endpoint" >> ~/.bash_profile
echo "export FW__REDIS_PORT=the-integer-port-value" >> ~/.bash_profile
echo "export Fw__REDIS_USERNAME=the-user-name" >> ~/.bash_profile
echo "export FW__REDIS_PASSWORD='the-password'" >> ~/.bash_profile
```

The service requires JDK 11 to build and run.

```
mvn clean install
mvn spring-boot:run
```
Copyright &copy; [Flywheel Digital](https://flywheeldigital.com)