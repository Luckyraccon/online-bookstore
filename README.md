# online-bookstore
bookstore sql database

## Database Configuration

The application connects to a local MySQL database named `Bookstore`.

- Host: localhost
- Port: 3306
- Username: root
- Password: Environment variable `MYSQL_PASSWORD`

Before running the application, set your local MySQL password in PowerShell:

```powershell
$env:MYSQL_PASSWORD = Read-Host "Enter your MySQL password" -MaskInput
```

Run the application from the same terminal so that Java can access the environment variable.

Do not hardcode your MySQL password in the source code or commit it to GitHub.