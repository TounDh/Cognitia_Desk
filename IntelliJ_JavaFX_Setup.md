# Setting up IntelliJ IDEA for JavaFX Development

This guide will help you set up IntelliJ IDEA to run JavaFX applications properly.

## Step 1: Download JavaFX SDK

1. Go to [https://gluonhq.com/products/javafx/](https://gluonhq.com/products/javafx/)
2. Download the JavaFX SDK for your operating system (Windows)
3. Extract the downloaded ZIP file to a location on your computer (e.g., `C:\javafx-sdk-17.0.11`)

## Step 2: Set up Path Variable in IntelliJ IDEA

1. Open IntelliJ IDEA
2. Go to File > Settings (or press Ctrl+Alt+S)
3. Navigate to Appearance & Behavior > Path Variables
4. Click the + button to add a new path variable
5. Name: `PATH_TO_FX`
6. Value: Path to the `lib` directory of your JavaFX SDK (e.g., `C:\javafx-sdk-17.0.11\lib`)
7. Click OK to save

## Step 3: Create a Run Configuration for MainFx

1. In IntelliJ IDEA, click on the dropdown next to the Run button in the toolbar
2. Select "Edit Configurations..."
3. Click the + button and select "Application"
4. Configure the following settings:
   - Name: `Run MainFx`
   - Main class: `tn.esprit.test.MainFx`
   - VM options: `--module-path ${PATH_TO_FX} --add-modules javafx.controls,javafx.fxml`
   - Working directory: `$PROJECT_DIR$`
   - Use classpath of module: `java_pi`
5. Click OK to save

## Step 4: Create a Run Configuration for QuizTest

1. In IntelliJ IDEA, click on the dropdown next to the Run button in the toolbar
2. Select "Edit Configurations..."
3. Click the + button and select "Application"
4. Configure the following settings:
   - Name: `Run QuizTest`
   - Main class: `tn.esprit.test.QuizTest`
   - VM options: `--module-path ${PATH_TO_FX} --add-modules javafx.controls,javafx.fxml`
   - Working directory: `$PROJECT_DIR$`
   - Use classpath of module: `java_pi`
5. Click OK to save

## Step 5: Run the Application

1. Select the appropriate run configuration from the dropdown in the toolbar
2. Click the Run button (green triangle) or press Shift+F10

## Alternative: Run with Maven

You can also run the application using Maven:

```bash
mvn clean javafx:run
```

This will use the configuration in the POM file and should work without additional setup.
