# SENG302 Team 600 Project

Home Helper project using ```gradle```, ```Spring Boot```, ```Thymeleaf```, and ```GitLab CI```.
This application allows a user to create an account for a renovation helper service including the ability to create
renovation records with rooms & tasks, search your own & public records & personalise your profile.

## Dependencies

This project requires Java version >=
21, [click here to get the latest stable OpenJDK release (as of time of writing)](https://jdk.java.net/21/)

## Technologies

This project makes use of several technologies that you will have to work with. Here are some helpful links to
documentation/resources for the big one:

- [Spring Boot](https://spring.io/projects/spring-boot) - Used to provide http server functionality
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa) - Used to implement JPA (Java Persistence API)
  repositories
- [h2](https://www.h2database.com/html/main.html) - Used as an SQL JDBC and embedded database
- [Thymeleaf](https://www.thymeleaf.org/) - A templating engine to render HTML on the server, as opposed to a separate
  client-side application (such as React)
- [Gradle](https://gradle.org/) - A build tool that greatly simplifies getting application up and running, even managing
  our dependencies (for those who did SENG202, you can think of Gradle as a Maven replacement)
- [Spring Boot Gradle Plugin](https://docs.spring.io/spring-boot/docs/3.0.2/gradle-plugin/reference/html/) - Allows us
  to more easily integrate our Spring Boot application with Gradle

## How to run

### 1 - Obtaining API Key

Before running the project locally, be sure to create an env.properties and set the GEOAPIFY_KEY to your own API key.

You can obtain the API key [here](To test out the implementation, be sure to obtain a Geoapify API key here

### 2 - Running the project

Visit our deployed production server (https://csse-seng302-team600.canterbury.ac.nz/prod/index)

Or, in the terminal from the root directory ...

On Linux & Windows:

```
./gradlew bootRun
```

By default, the application will run on local port 8080 [http://localhost:8080](http://localhost:8080)

### 3 - Using the application

Default users (use to login for testing purposes):
| Email | Password |
| ----- | -------- |
| john@example.com | P4$$word |
| jane@example.com | P4$$word |

Home page link: http://localhost:8080/index

## External APIs / Libraries

#### GeoAPIFY

- This is used for location autocomplete and IP Geolocation

#### Bucket4j 7.6.0 External API

- This is to implement the limit on daily usage for the GEOAPIFY API key

#### Perspective API

- This is used for tag moderation to prevent profanity.

#### Spring WebSockets

- This is used for our notification system, for users to subscribe and listen to different channels.

#### GSAP and AnimeJS

- This is used for animations related to the jackpot.

## How to run tests

- Right-click on the test folder at src/test
- Hover over More Run/Debug
- Click run 'Tests' in 'homehelper.test' with Coverage
- If a pop-up asks for unit, integration or cucumber the type you want to see
- If you would like to change the tests you are running (unit/integration/cucumber/end-to-end):
    - Click on the elephant next to the green run arrow at the top of Intellij
    - Click edit configurations
    - Under run enter either ':integration', ':unit', ':cucumber', or ':end2end'
    - Press apply then run

## Contributors

- SENG302 teaching team
- Samuel Cummins (scu39)
- Katherine Irving Seguel (kir21)
- Wen Sheng Thong (wst44)
- Caitlin Tam (cta108)
- Nathan Smith (nsm96)
- Dylan Spackman (dsp64)
- Levi Murdoch (lmu58)

## References

- [Spring Boot Docs](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/)
- [Spring JPA docs](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Thymeleaf Docs](https://www.thymeleaf.org/documentation.html)
- [Learn resources](https://learn.canterbury.ac.nz/course/view.php?id=17797&section=8)
- [Registration email](https://eng-git.canterbury.ac.nz/seng302-2025/team-600/-/wikis/Registration-Email-Spike-1)
- [Location Autocomplete API](https://eng-git.canterbury.ac.nz/seng302-2025/team-600/-/wikis/Location%20Autocomplete%20API)
- [API Rate Limiter](https://eng-git.canterbury.ac.nz/seng302-2025/team-600/-/wikis/API%20Rate%20Limiter%20Spike)
- [Perspective API Docs](https://eng-git.canterbury.ac.nz/seng302-2025/team-600/-/wikis/Perspective%20API%20Spike)
- [Spring Websockets Docs](https://eng-git.canterbury.ac.nz/seng302-2025/team-600/-/wikis/Spring%20WebSocket%20Spike)
- [GSAP and AnimeJS Docs](https://eng-git.canterbury.ac.nz/seng302-2025/team-600/-/wikis/Spin-animation-implementation-of-wheel-Spike)

#### Licensing

This project bundles the Google Comment Analyzer (Perspective) Java client library as part of Perspective API:

- **Library:** `google-api-services-commentanalyzer` v1alpha1-rev20200813-1.31.0
- **License:** Apache 2.0 (see [LICENSE](./LICENSE))
- **Service Terms:** Google APIs Terms of Service ([developers.google.com/terms](https://developers.google.com/terms))

This project also makes use of SVGs sourced from [SvgRepo](https://www.svgrepo.com)

- The [Bomb Icon] is published under the [Apache License](https://www.svgrepo.com/page/licensing/#Apache)