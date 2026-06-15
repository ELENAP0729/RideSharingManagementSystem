env file
```
-Djdbc.uri=jdbc:postgresql://localhost:5433/rideshare
-Djdbc.username=rideshare_owner
-Djdbc.password=123sql
-Dcors.origins.ui=http://localhost:3000
-Djwt.secret=7zRrC0HsdVyzOAUrH+1FyN2+Iqv7QlM9A6oU0q7Qi+k=
-Djwt.timeToLive.seconds=60
-Djwt.issuer=rideShare_api
-Dcookies.timeToLive.seconds=36000000
-Dcookies.domain=localhost
-Dcookies.secure=false
-Dadmin.username=admin
-Dadmin.password=admin
```

Postman invite link, I reccomend getting Postman Desktop so you can directly use the requests I've saved in there. 
https://app.getpostman.com/join-team?invite_code=0ec1b79bbd46c19d06a9eda4adfedb3f73ce89c5141a34d2d57c62edb80a472f&target_code=78c8809d5d44afdd95cee72e8ecd8f9a

Render-deployed app link：[https://rideshare-ui.onrender.com/login](https://rideshare-ui.onrender.com/login)

AI Usage<br>

This project made limited use of AI tools (ChatGPT) to support the development process.<br>
AI assistance was applied in the following areas:<br>  

 Testing Support<br>
- Drafting initial JUnit test cases for boundary value analysis and equivalence partitioning.<br>
- Suggesting approaches for mutation testing and data flow testing.<br>  

 Architecture & Design<br>
- Clarifying layered architecture concepts (presentation, service, domain, data source layers).<br>
- Providing examples of domain model diagrams and use case specifications.<br>

 Frontend–Backend Integration<br>
- Suggesting React component structures for schedule and availability UIs.<br>
- Providing backend API examples to connect with the database.<br>

 Documentation<br>
- Drafting README sections, including explanations of setup steps and usage.<br>
- Providing examples of SQL schema definitions for the database layer.<br>

All AI-generated outputs were reviewed, adapted, and verified by the development team before being included in the project. 
AI suggestions served as a starting point or reference, never as a final solution.





