# OmniTest Framework

A robust, modular, and scalable Selenium WebDriver-based test automation framework built with Java, designed for comprehensive testing across Web, API, and Database layers.

## 🚀 Features

- **Multi-layer Testing**: Web UI, API, and Database testing in a single framework
- **Page Object Model**: Clean separation of page logic and test logic
- **Data-Driven Testing**: Excel-based test data management with multi-sheet support
- **Parallel Execution**: Thread-safe execution with TestNG
- **Comprehensive Reporting**: ExtentReports 5, Allure, and TestNG HTML reports
- **Cross-Browser Support**: Chrome, Firefox, Edge with WebDriverManager
- **Configuration Management**: Environment-specific property files
- **Robust Logging**: Log4j 2 with configurable log levels
- **Screenshot Capture**: Automatic screenshots on test failures
- **Database Integration**: JDBC support for MySQL and PostgreSQL
- **API Testing**: RestAssured integration for API validation

## 🏗️ Architecture

```
OmniTestFramework/
├── src/main/java/com/companyname/omnitest/
│   ├── base/                    # Base classes for test setup
│   ├── data/                    # Data management and Excel utilities
│   ├── models/                  # Data models and POJOs
│   ├── pages/                   # Page Object Model classes
│   ├── api/                     # API testing components
│   ├── db/                      # Database utilities
│   ├── listeners/               # TestNG listeners
│   ├── reporters/               # Reporting utilities
│   ├── utils/                   # Common utilities
│   └── constants/               # Framework constants
├── src/test/java/               # Test classes
├── src/test/resources/          # Test resources
│   ├── config/                  # Configuration files
│   ├── testdata/                # Excel test data files
│   ├── drivers/                 # WebDriver binaries (optional)
│   └── suites/                  # TestNG suite files
└── test-output/                 # Generated reports and screenshots
```

## 🛠️ Prerequisites

- Java 11 or higher
- Maven 3.6 or higher
- Chrome/Firefox/Edge browser (for local execution)

## 📋 Installation & Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd OmniTestFramework
   ```

2. **Install dependencies**
   ```bash
   mvn clean install
   ```

3. **Configure the framework**
   - Update `src/test/resources/config/config.properties` with your application URLs and settings
   - Modify browser and environment settings as needed

## 🔧 Configuration

### Browser Configuration
```properties
browser=chrome              # chrome, firefox, edge
browser.headless=false      # true for headless execution
browser.maximize=true       # maximize browser window
```

### Application Configuration
```properties
app.url=https://your-app.com
environment=dev             # dev, staging, prod
```

### Database Configuration
```properties
db.url=jdbc:mysql://localhost:3306/test
db.username=root
db.password=your-password
```

## 🧪 Running Tests

### Command Line Execution

1. **Run all tests**
   ```bash
   mvn test
   ```

2. **Run specific test class**
   ```bash
   mvn test -Dtest=LoginTest
   ```

3. **Run with specific browser**
   ```bash
   mvn test -Dbrowser=firefox
   ```

4. **Run with TestNG suite**
   ```bash
   mvn test -DsuiteXmlFile=src/test/resources/suites/testng.xml
   ```

### IDE Execution
- Import the project into IntelliJ IDEA or Eclipse
- Run tests directly from the IDE using TestNG plugin

## 📊 Test Data Management

### Excel Structure
Each test class should have a corresponding Excel file in `src/test/resources/testdata/`:

- **TestCaseList**: Overview of test cases
- **InputData**: Input parameters for tests
- **ExpectedData**: Expected results
- **ConfigData**: Configuration specific to test cases

### Example Excel Structure:
```
LoginTest.xlsx
├── TestCaseList (TestCaseID, TestMethod, Description)
├── InputData (TestCaseID, Username, Password)
├── ExpectedData (TestCaseID, ExpectedTitle, ExpectedMessage)
└── ConfigData (TestCaseID, Environment, Browser)
```

### Using Test Data in Tests
```java
@Test(dataProvider = "testData", dataProviderClass = DataProviderClass.class)
public void loginTest(TestData testData) {
    String username = testData.getInput("username");
    String password = testData.getInput("password");
    String expectedTitle = testData.getExpected("title");
    
    // Test implementation
}
```

## 📝 Writing Tests

### Web Test Example
```java
public class LoginTest extends BaseTest {
    
    @Test(description = "Verify user login functionality")
    public void loginTest() {
        LoginPage loginPage = new LoginPage(driver);
        
        loginPage.enterUsername("testuser");
        loginPage.enterPassword("testpass");
        loginPage.clickLogin();
        
        Assert.assertTrue(loginPage.isLoginSuccessful());
    }
}
```

### API Test Example
```java
public class UserApiTest extends BaseTest {
    
    @Test(description = "Verify user creation API")
    public void createUserTest() {
        Response response = apiClient
            .post("/users", userPayload)
            .then()
            .statusCode(201)
            .extract().response();
            
        String userId = response.jsonPath().getString("id");
        Assert.assertNotNull(userId);
    }
}
```

### Database Test Example
```java
public class UserDbTest extends BaseTest {
    
    @Test(description = "Verify user data in database")
    public void verifyUserInDatabase() {
        String query = "SELECT * FROM users WHERE email = 'test@example.com'";
        ResultSet result = dbManager.executeQuery(query);
        
        Assert.assertTrue(result.next());
        Assert.assertEquals("John Doe", result.getString("name"));
    }
}
```

## 📈 Reporting

The framework generates multiple types of reports:

1. **ExtentReports**: Rich HTML reports with screenshots
   - Location: `test-output/html-report/ExtentReport.html`

2. **Allure Reports**: Interactive test reports
   - Generate: `mvn allure:serve`

3. **TestNG Reports**: Standard TestNG HTML reports
   - Location: `test-output/testng-results.xml`

### Viewing Reports
```bash
# Open ExtentReports
open test-output/html-report/ExtentReport.html

# Generate and serve Allure reports
mvn allure:serve
```

## 🔍 Logging

Logs are configured using Log4j 2:
- **Console**: Real-time logging to console
- **File**: Persistent logging to `logs/omnitest.log`

### Log Levels
- `DEBUG`: Detailed debugging information
- `INFO`: General information
- `WARN`: Warning messages
- `ERROR`: Error messages

## 🔧 Utilities

### Screenshot Capture
```java
String screenshotPath = ScreenshotUtils.captureScreenshot(driver, "test_failure");
```

### Configuration Reading
```java
String baseUrl = ConfigReader.getProperty("app.url");
int timeout = ConfigReader.getIntProperty("timeout.implicit", 10);
```

### JSON Utilities
```java
String jsonString = JsonUtils.toJsonString(object);
Object parsedObject = JsonUtils.fromJsonString(jsonString, MyClass.class);
```

## 🧩 Extending the Framework

### Adding New Page Objects
1. Create a new class in `src/main/java/com/companyname/omnitest/pages/`
2. Extend or use the Page Factory pattern
3. Implement page-specific methods

### Adding New Utilities
1. Create utility classes in `src/main/java/com/companyname/omnitest/utils/`
2. Follow the existing patterns for error handling and logging

### Custom Test Listeners
1. Implement TestNG's `ITestListener` interface
2. Add to `src/main/java/com/companyname/omnitest/listeners/`
3. Configure in TestNG suite XML

## 🚀 CI/CD Integration

### Maven Commands for CI
```bash
# Clean and test
mvn clean test

# Generate reports
mvn surefire-report:report
mvn allure:report

# Package results
mvn package
```

### Docker Support
The framework can be containerized for CI/CD pipelines:
```dockerfile
FROM openjdk:11-jre-slim
COPY target/ /app/
WORKDIR /app
CMD ["mvn", "test"]
```

## 🔧 Troubleshooting

### Common Issues

1. **WebDriver Issues**
   - Ensure browsers are installed
   - Check WebDriverManager configuration
   - Verify headless mode settings

2. **Test Data Issues**
   - Verify Excel file paths
   - Check TestCaseID mapping
   - Ensure proper sheet names

3. **Database Connection Issues**
   - Verify database URL and credentials
   - Check database driver dependencies
   - Ensure database is accessible

### Debug Mode
Run tests with debug logging:
```bash
mvn test -Dlog4j.configurationFile=src/test/resources/log4j2-debug.xml
```

## 📚 Dependencies

- **Selenium WebDriver 4.15.0**: Web automation
- **TestNG 7.8.0**: Test framework
- **RestAssured 5.3.2**: API testing
- **Apache POI 5.2.4**: Excel operations
- **ExtentReports 5.1.1**: Test reporting
- **Log4j 2.20.0**: Logging framework
- **Jackson 2.15.2**: JSON processing
- **MySQL/PostgreSQL drivers**: Database connectivity

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Refer to the documentation

---

**OmniTest Framework** - Built for comprehensive, scalable test automation 🚀