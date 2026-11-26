# Salesforce Selenium Framework

Set the valid Salesforce test credentials before running tests:

```powershell
$env:SALESFORCE_USERNAME="your-valid-username"
$env:SALESFORCE_PASSWORD="your-valid-password"
mvn clean test
```

Override browser or execution mode:

```powershell
mvn clean test -Dbrowser=firefox -Dheadless=true
```

Supported browser values: `chrome`, `firefox`, `edge`.
