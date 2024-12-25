# Help from ChatGPT to create Makefile
# Define directories
SRC_DIR = LUBank
BUILD_DIR = anp426

# Java source files
JAVA_FILES = $(SRC_DIR)/LUBank.java #$(SRC_DIR)/AccountCLI.java $(SRC_DIR)/PurchaseCLI.java $(SRC_DIR)/PaymentCLI.java $(SRC_DIR)/LoanCLI.java

# Jar and class files
JAR_FILE = anp426.jar
CLASS_FILES = $(JAVA_FILES:.java=.class)

# Compile .java files into .class files in the build directory
compile:
	javac -d $(BUILD_DIR) $(JAVA_FILES)
	
# Create the JAR file with Manifest.txt
	jar cfmv $(JAR_FILE) $(BUILD_DIR)/Manifest.txt -C $(BUILD_DIR) LUBank.class

# Run the application
run:
	java -jar $(JAR_FILE)

# Clean up .class files and the JAR file
clean:
	rm -f $(BUILD_DIR)/*.class $(JAR_FILE)
