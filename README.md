# Vet Database Project
Final project for the vet database application

# Project Resources
[JavaFx 22.0.2 Docs](https://openjfx.io/javadoc/22/)

# Credits
 - Daniel H.
 - Shawn B.



# App Use And Overview:
The app has two interfaces, one for a normal user or client and one for employees.
users can only update their phone number as a way to keep contact but can use the app 
to view information regarding their bill and pets appointment information. 
Employees can create a user using the button "Create User" on the left hand 
side bar. Each user needs a unique username.

By double clicking a user in the populated list of users a new tab will open with 
the users information including their pets. Clicking a pet in the populated list will
generate a list of appointments, it will also allow you to create an appointment with a 
date and description. Upon completing this initial appointment employees may add 
Invoices with descriptions and cost which will update the users bill. Both the user and 
employees can view the bill. 

The app is designed as a patient portal for clients at a Vet Clinic and a tool for 
the employees of said clinic to manage and disperse important client information in 
an orderly fashion. 

# Buisness Rules

Each User stores the data for the client including contact information. This
is currently kept for records meaning deleting the User is only possible through
manipulation of the database. Patients are connected to users through the user_id 
and appointments connect both patients and employees to keep track of who is 
monitoring each appointment.

# Divying up the project

In creating the project we both generally agreed about the overall visual style. Work
fell to who had time taking an agreed upon task, making it known the task was being taken,
and completing said task.
