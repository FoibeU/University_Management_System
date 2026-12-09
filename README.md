University Management System
------------------------------

The University Management System is a console application written in Java. It helps a university keep track of its students, courses and enrollments. Users can add and remove students and courses, enroll students in courses, record grades, and see each student with their courses and GPA. All the data is saved in a PostgreSQL database, so nothing is lost when the program closes.
The project was built as the Java Backend Phase 1 Capstone. It is divided into three labs. Lab 1 is about object-oriented design: a Person class is the parent of Student and Instructor, and undergraduate and graduate students each calculate their GPA in their own way. Lab 2 connects the program to PostgreSQL with JDBC, using DAO classes and PreparedStatements to keep the database code separate and safe from SQL injection. Lab 3 brings everything together in a menu-driven console application that handles invalid input and database errors without crashing.

How to run it
--------------

1. Clone the repository and open the folder in IntelliJ IDEA.
2. Create a database called university_db in PostgreSQL, then run the file sql/schema.sql on it. This creates the tables and adds some sample data.
3. Make a copy of .env.example and name the copy .env. Open it and replace your_password_here with your own PostgreSQL password. The .env file stays on your computer and is never uploaded to GitHub, so your password stays private.
4. Create a folder called lib in the project, put the PostgreSQL driver .jar inside it, then right-click the jar in IntelliJ and choose Add as Library.
5. Right-click the src folder and choose Mark Directory as → Sources Root.
6. Open UniversityConsoleApp.java and click the green run button next to main.

   How to Contribute to this project
   --------------------------------
 Anyone is welcome to improve this project. Please follow these steps so that every change can be reviewed before it is added.
1. Fork the repository. Click the Fork button at the top of this page to make your own copy on GitHub.
2. Clone your copy to your computer:
    git clone https://github.com/YOUR-USERNAME/University_Management_System.git
3. Create a new branch for your change, and give it a name that describes what you are doing:
     git switch -c add-yourcontribution
4. Make your changes and test them by running the application. Make sure the code still compiles and that the menu options you touched still work.
5. Commit your changes with a short message that explains what you did:
       git add . , git commit -m "Add your  contribution", git push origin your contribution

By contributing you have to look on the things we didn't do and an other things for pushing you have to create the pull request with some message and wait for merging. 
   

   
    





