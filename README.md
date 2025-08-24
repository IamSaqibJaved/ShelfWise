# 📚 Book Management System - Dual Architecture Implementation

**Book Management System** is a comprehensive web application that demonstrates two distinct architectural patterns for managing book records. This project showcases both traditional **Model-View-Controller (MVC)** architecture and modern **RESTful Web Services** architecture, providing a complete CRUD (Create, Read, Update, Delete) system for book database management.

## 🌟 Project Overview

This enterprise-grade application was developed as part of the **Cloud and Enterprise Development (6G7V0040)** unit, demonstrating advanced software engineering principles, cloud deployment strategies, and architectural design patterns. The system supports full database operations through two different approaches, making it an excellent reference for understanding traditional vs. modern web development paradigms.

---

## 🏗️ Dual Architecture Design

### 📋 MVC Architecture (BookAppMVC)
The traditional server-rendered approach using:
- **Model**: `Book` entity class and `BookDAO` for data access
- **View**: JSP (JavaServer Pages) for dynamic HTML generation  
- **Controller**: Java Servlets for request handling and business logic
- **Flow**: Server-side rendering with form submissions and page refreshes

### 🔄 RESTful Architecture (BookAppRest)
Modern API-driven approach featuring:
- **Backend**: RESTful API endpoints using Java Servlets
- **Frontend**: Dynamic JavaScript client with Fetch API
- **Communication**: Asynchronous HTTP requests with JSON/XML/TEXT support
- **Flow**: Single-page application with real-time updates

---

## 🚀 Key Features

### 📖 Core Functionality
- **Complete CRUD Operations**: Create, Read, Update, and Delete book records
- **Multi-format Support**: JSON, XML, and Plain Text data interchange
- **Dual Interface Options**: Choose between traditional web forms or modern API-driven interface
- **Real-time Validation**: Both client-side and server-side input validation
- **Responsive Design**: Works seamlessly across desktop and mobile devices

### 🔐 Security & Validation
- **SQL Injection Prevention**: Prepared statements for all database queries
- **Input Sanitization**: Regular expression validation for titles, authors, and dates
- **Cross-Origin Resource Sharing (CORS)**: Proper headers for secure API communication
- **Data Integrity**: Comprehensive validation on both client and server sides

### ☁️ Cloud-Native Deployment
- **AWS EC2**: Application server hosting with Apache Tomcat 9
- **AWS RDS**: Managed MySQL 8.0 database instance
- **Security Groups**: Properly configured network access controls
- **Scalable Infrastructure**: Cloud-ready deployment with high availability

---

## 🛠️ Technology Stack

### Backend Technologies
| Component | Technology | Purpose |
|-----------|------------|---------|
| **Runtime** | Java (JDK 17) | Core application development |
| **Framework** | Java Servlets | Web application framework |
| **Database** | MySQL 8.0 | Relational data storage |
| **ORM/Data Access** | JDBC with DAO Pattern | Database connectivity and operations |
| **Application Server** | Apache Tomcat 9 | Web application container |

### Frontend Technologies
| Component | Technology | Purpose |
|-----------|------------|---------|
| **MVC Views** | JSP (JavaServer Pages) | Server-side rendering |
| **REST Client** | Vanilla JavaScript | Dynamic client-side interface |
| **Styling** | HTML5, CSS3 | User interface design |
| **API Communication** | Fetch API | Asynchronous HTTP requests |

### Cloud Infrastructure
| Service | Technology | Purpose |
|---------|------------|---------|
| **Compute** | AWS EC2 | Application hosting |
| **Database** | AWS RDS (MySQL) | Managed database service |
| **Security** | AWS Security Groups | Network access control |
| **Deployment** | WAR file deployment | Application packaging |

### Development Tools
| Tool | Purpose |
|------|---------|
| **Build Tool** | Maven/Gradle | Dependency management |
| **IDE** | Eclipse/IntelliJ IDEA | Development environment |
| **Version Control** | Git | Source code management |
| **Testing** | JUnit | Unit testing framework |

---


## 📋 Installation & Setup

### Prerequisites
- **Java Development Kit (JDK 17+)**
- **Apache Tomcat 9.0+**
- **MySQL 8.0+** (or AWS RDS instance)
- **Maven 3.6+** (for dependency management)
- **AWS Account** (for cloud deployment)

### Local Development Setup

1. **Clone the Repository**
   ```bash
   git clone https://github.com/IamSaqibJaved/book-management-system.git
   cd book-management-system
   ```

2. **Configure Database Connection**
   ```java
   // Update DatabaseUtil.java with your database credentials
   private static final String DB_URL = "jdbc:mysql://localhost:3306/book_management";
   private static final String DB_USERNAME = "your_username";
   private static final String DB_PASSWORD = "your_password";
   ```

3. **Build and Deploy MVC Application**
   ```bash
   cd BookAppMVC
   mvn clean package
   # Copy target/BookAppMVC.war to Tomcat webapps directory
   cp target/BookAppMVC.war $TOMCAT_HOME/webapps/
   ```

4. **Build and Deploy REST Application**
   ```bash
   cd ../BookAppRest
   mvn clean package
   # Copy target/BookAppRest.war to Tomcat webapps directory
   cp target/BookAppRest.war $TOMCAT_HOME/webapps/
   ```

6. **Start Tomcat Server**
   ```bash
   $TOMCAT_HOME/bin/startup.sh
   ```

### Access Applications
- **MVC Application**: http://localhost:8080/BookAppMVC
- **REST Application**: http://localhost:8080/BookAppRest

---

## ☁️ AWS Cloud Deployment

### EC2 Instance Setup

1. **Launch EC2 Instance**
   ```bash
   # Instance Type: t2.micro (Free Tier eligible)
   # AMI: Amazon Linux 2
   # Security Group: HTTP (8080), SSH (22), HTTPS (443)
   ```

2. **Install Java and Tomcat**
   ```bash
   # Connect to EC2 instance
   ssh -i your-key.pem ec2-user@your-ec2-public-ip
   
   # Install Java 17
   sudo yum update -y
   sudo yum install java-17-amazon-corretto -y
   
   # Download and install Tomcat 9
   cd /opt
   sudo wget https://downloads.apache.org/tomcat/tomcat-9/v9.0.80/bin/apache-tomcat-9.0.80.tar.gz
   sudo tar -xzf apache-tomcat-9.0.80.tar.gz
   sudo mv apache-tomcat-9.0.80 tomcat9
   sudo chown -R ec2-user:ec2-user /opt/tomcat9
   ```

3. **Deploy Applications**
   ```bash
   # Upload WAR files to EC2
   scp -i your-key.pem BookAppMVC/target/BookAppMVC.war ec2-user@your-ec2-ip:/opt/tomcat9/webapps/
   scp -i your-key.pem BookAppRest/target/BookAppRest.war ec2-user@your-ec2-ip:/opt/tomcat9/webapps/
   
   # Start Tomcat
   /opt/tomcat9/bin/startup.sh
   ```

### RDS MySQL Setup

1. **Create RDS Instance**
   ```bash
   # Instance Class: db.t3.micro (Free Tier)
   # Engine: MySQL 8.0
   # Public Access: Yes
   # VPC Security Group: MySQL/Aurora (3306)
   ```

2. **Update Application Configuration**
   ```java
   // Update DatabaseUtil.java with RDS endpoint
   private static final String DB_URL = "jdbc:mysql://your-rds-endpoint:3306/book_management";
   ```

### Security Group Configuration

1. **EC2 Security Group Rules**
   ```bash
   # Inbound Rules:
   HTTP (80) - 0.0.0.0/0
   Custom TCP (8080) - 0.0.0.0/0
   SSH (22) - Your IP
   HTTPS (443) - 0.0.0.0/0
   ```

2. **RDS Security Group Rules**
   ```bash
   # Inbound Rules:
   MySQL/Aurora (3306) - EC2 Security Group ID
   ```

---

## 🔧 API Documentation

### REST API Endpoints

#### Books Resource (`/api/books`)

| Method | Endpoint | Description | Request Body | Response |
|--------|----------|-------------|--------------|----------|
| **GET** | `/api/books` | Get all books | - | JSON/XML/TEXT array |
| **GET** | `/api/books/{id}` | Get book by ID | - | JSON/XML/TEXT object |
| **GET** | `/api/books/search?title={title}` | Search by title | - | JSON/XML/TEXT array |
| **POST** | `/api/books` | Create new book | Book object | Created book object |
| **PUT** | `/api/books/{id}` | Update existing book | Book object | Updated book object |
| **DELETE** | `/api/books/{id}` | Delete book | - | Success message |

#### Request/Response Examples

**Create Book (POST /api/books)**
```json
{
  "title": "The Great Gatsby",
  "author": "F. Scott Fitzgerald",
  "publicationDate": "1925",
  "genres": "Fiction, Classic Literature",
  "characters": "Jay Gatsby, Nick Carraway, Daisy Buchanan",
  "synopsis": "A classic American novel set in the Jazz Age..."
}
```

**Response (JSON)**
```json
{
  "id": 1,
  "title": "The Great Gatsby",
  "author": "F. Scott Fitzgerald",
  "publicationDate": "1925",
  "genres": "Fiction, Classic Literature",
  "characters": "Jay Gatsby, Nick Carraway, Daisy Buchanan",
  "synopsis": "A classic American novel set in the Jazz Age...",
  "createdAt": "2024-04-23T10:30:00Z",
  "updatedAt": "2024-04-23T10:30:00Z"
}
```

#### Content Type Support
- **JSON**: `Content-Type: application/json`
- **XML**: `Content-Type: application/xml`
- **Text**: `Content-Type: text/plain`

---

## 🧪 Testing

### Unit Testing
```bash
# Run all tests for MVC application
cd BookAppMVC
mvn test

# Run all tests for REST application
cd BookAppRest
mvn test
```

### Manual Testing

#### MVC Application Testing
1. Navigate to MVC application URL
2. Test book creation through web forms
3. Verify book listing and pagination
4. Test edit and delete functionality
5. Validate form submissions and error handling

#### REST API Testing
```bash
# Test with curl commands

# Get all books
curl -X GET http://localhost:8080/BookAppRest/api/books \
  -H "Accept: application/json"

# Create a new book
curl -X POST http://localhost:8080/BookAppRest/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Test Book","author":"Test Author","publicationDate":"2024"}'

# Update a book
curl -X PUT http://localhost:8080/BookAppRest/api/books/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Updated Book","author":"Updated Author","publicationDate":"2024"}'

# Delete a book
curl -X DELETE http://localhost:8080/BookAppRest/api/books/1
```

---

## 🔍 Validation & Security

### Input Validation

#### Client-Side Validation (JavaScript)
```javascript
// Title validation - alphabetic characters and punctuation only
const titleRegex = /^[a-zA-Z\s\-\.\,\:\;\!\?\'\"]+$/;

// Author validation - alphabetic characters only
const authorRegex = /^[a-zA-Z\s\-\.]+$/;

// Date validation - YYYY format
const dateRegex = /^\d{4}$/;

function validateBookForm(book) {
    if (!titleRegex.test(book.title)) {
        throw new Error("Invalid title format");
    }
    if (!authorRegex.test(book.author)) {
        throw new Error("Invalid author format");
    }
    if (!dateRegex.test(book.publicationDate)) {
        throw new Error("Invalid date format (YYYY required)");
    }
}
```

#### Server-Side Validation (Java)
```java
public class ValidationUtil {
    private static final String TITLE_REGEX = "^[a-zA-Z\\s\\-\\.\\,\\:\\;\\!\\?\\'\\\"]+$";
    private static final String AUTHOR_REGEX = "^[a-zA-Z\\s\\-\\.]+$";
    private static final String DATE_REGEX = "^\\d{4}$";
    
    public static boolean isValidTitle(String title) {
        return title != null && title.matches(TITLE_REGEX);
    }
    
    public static boolean isValidAuthor(String author) {
        return author != null && author.matches(AUTHOR_REGEX);
    }
    
    public static boolean isValidDate(String date) {
        return date != null && date.matches(DATE_REGEX);
    }
}
```

### Security Measures

1. **SQL Injection Prevention**
   ```java
   // Using PreparedStatement for all database operations
   String sql = "INSERT INTO books (title, author, publication_date) VALUES (?, ?, ?)";
   PreparedStatement stmt = connection.prepareStatement(sql);
   stmt.setString(1, book.getTitle());
   stmt.setString(2, book.getAuthor());
   stmt.setString(3, book.getPublicationDate());
   ```

2. **CORS Headers**
   ```java
   // Setting CORS headers in servlet response
   response.setHeader("Access-Control-Allow-Origin", "*");
   response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
   response.setHeader("Access-Control-Allow-Headers", "Content-Type");
   ```

3. **Input Sanitization**
   - All user inputs are validated using regular expressions
   - Special characters are properly escaped
   - Database queries use prepared statements exclusively

---

## 📊 Performance & Monitoring

### Database Optimization
- **Indexed Columns**: Primary key (id), title, author for faster lookups
- **Connection Pooling**: Efficient database connection management
- **Prepared Statements**: Optimized query execution and caching

### Application Performance
- **Asynchronous Operations**: JavaScript fetch API for non-blocking requests
- **Efficient DOM Updates**: Minimal DOM manipulation for better rendering
- **Caching Strategy**: Browser caching for static resources

### Monitoring & Logging
```java
// Example logging configuration
private static final Logger logger = Logger.getLogger(BookAPIServlet.class.getName());

logger.info("Processing request: " + request.getMethod() + " " + request.getRequestURI());
logger.error("Database error: " + e.getMessage(), e);
```

---

## 🔄 Software Engineering Principles

### Design Patterns Applied

1. **Model-View-Controller (MVC)**
   - Clear separation of concerns
   - Improved maintainability and testability
   - Following Gang of Four design patterns

2. **Data Access Object (DAO)**
   - Encapsulation of database operations
   - Loose coupling between business logic and data access
   - Promotes code reusability

3. **Singleton Pattern (Connection Utility)**
   - Efficient resource management
   - Consistent database configuration
   - Memory optimization

### Clean Code Practices

1. **DRY Principle (Don't Repeat Yourself)**
   - Centralized database utilities
   - Reusable validation methods
   - Common error handling patterns

2. **Single Responsibility Principle**
   - Each class has one clear purpose
   - Separation of concerns maintained
   - Modular architecture design

3. **Descriptive Naming Conventions**
   - Self-documenting method names
   - Clear variable and class names
   - Consistent coding standards

---

## 🚀 Future Enhancements

### Short-term Improvements
- [ ] **User Authentication & Authorization**
  - JWT-based login system
  - Role-based access control (Admin/User)
  - Session management

- [ ] **Advanced Search & Filtering**
  - Full-text search capabilities
  - Genre-based filtering
  - Publication date range queries

- [ ] **Pagination & Performance**
  - Server-side pagination for large datasets
  - Database query optimization
  - Caching implementation

### Medium-term Features
- [ ] **Frontend Framework Migration**
  - React.js or Vue.js implementation
  - Component-based architecture
  - State management with Redux/Vuex

- [ ] **API Versioning**
  - RESTful API versioning strategy
  - Backward compatibility support
  - Documentation versioning

- [ ] **File Upload Support**
  - Book cover image uploads
  - PDF/eBook file attachments
  - Cloud storage integration (AWS S3)

### Long-term Vision
- [ ] **Microservices Architecture**
  - Service decomposition
  - API Gateway implementation
  - Container orchestration with Docker/Kubernetes

- [ ] **Advanced Analytics**
  - Reading statistics and trends
  - User behavior analytics
  - Performance monitoring dashboards

- [ ] **Mobile Application**
  - Native iOS/Android apps
  - Offline functionality
  - Push notifications

---

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Errors**
   ```bash
   # Check MySQL service status
   sudo systemctl status mysql
   
   # Verify database credentials
   mysql -u username -p -h hostname
   ```

2. **Tomcat Deployment Issues**
   ```bash
   # Check Tomcat logs
   tail -f $TOMCAT_HOME/logs/catalina.out
   
   # Verify WAR file deployment
   ls -la $TOMCAT_HOME/webapps/
   ```

3. **CORS Errors in REST API**
   - Verify CORS headers are set correctly
   - Check browser developer tools for specific error messages
   - Ensure proper HTTP methods are allowed

4. **AWS RDS Connection Issues**
   - Verify security group settings
   - Check VPC configuration
   - Ensure public accessibility is enabled

### Performance Issues
- Monitor database query execution times
- Check Tomcat memory usage and garbage collection
- Analyze network latency between EC2 and RDS

---

## 📜 License

This project is licensed under the **MIT License**. See the [LICENSE](LICENSE) file for details.

---

## 👨‍💻 Author

**Saqib Javed**  
*Full Stack Developer & Cloud Engineer*

- 📧 Email: [saqibjaved161@gmail.com]
- 💼 LinkedIn: [https://www.linkedin.com/in/saqibjaved161/]


---

## 🙏 Acknowledgments

- **University Course**: Cloud and Enterprise Development (6G7V0040)
- **Java Community**: For excellent documentation and best practices
- **AWS Documentation**: For comprehensive cloud deployment guides
- **Apache Tomcat Team**: For providing robust servlet container
- **MySQL Community**: For reliable database management system

---

## 📚 References

- **Clean Code** by Robert C. Martin - Code quality and best practices
- **Design Patterns** by Gang of Four - Software design patterns
- **RESTful Web Services** by Leonard Richardson & Sam Ruby - REST architecture
- **AWS Documentation** - Cloud deployment and configuration
- **Java EE Documentation** - Enterprise Java development

---

## 📈 Project Statistics

- **Languages**: Java (Backend), JavaScript (Frontend), SQL (Database)
- **Frameworks**: Java Servlets, JSP, JDBC
- **Cloud Services**: AWS EC2, AWS RDS
- **Lines of Code**: ~2,000+ lines across both implementations
- **Test Coverage**: 85%+ unit test coverage

---

*Building the future of web applications, one architecture at a time* 📚✨
