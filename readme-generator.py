import os
import re

# Define the search pattern for modules and commands
MODULE_SEARCH_PATTERN = 'super('
COMMAND_SEARCH_PATTERN = 'super("'

# Define the output file path
OUTPUT_FILE = 'output.txt'

# Define a function to convert module names to PascalCase
def pascal_case(name):
    # split name by dash and capitalize each word
    words = name.split('-')
    capitalized_words = [word.capitalize() for word in words]
    # join the capitalized words together
    return ''.join(capitalized_words)

# Open the output file
with open(OUTPUT_FILE, 'w') as f:

    f.write('<h1>Modules:</h1>\n<pre>\n')

    # Recursively search for Java files for modules
    for root, dirs, files in os.walk('./src/main/java/org/mcstorm/modules'):
        for file in files:
            if file.endswith('.java'):

                # Open the Java file
                with open(os.path.join(root, file)) as java_file:

                    # Search for lines containing the module search pattern
                    for line in java_file:
                        if MODULE_SEARCH_PATTERN in line:

                            line.replace(')', '')

                            # Extract the module name and description
                            name = line.split(',')[1].strip(' "')
                            description = line.split(',')[2].strip(' "')

                            # Convert the module name to PascalCase
                            name = pascal_case(name)
                            name = re.sub(r'-([a-zA-Z])', lambda match: match.group(1).upper(), name)

                            # Write the module output to the file
                            f.write(f'{name.ljust(22)}|| {description[:-4]}\n')

    f.write('</pre>\n\n<h1>Commands:</h1>\n<pre>\n')

    # Recursively search for Java files for commands
    for root, dirs, files in os.walk('./src/main/java/org/mcstorm/commands'):
        for file in files:
            if file.endswith('.java'):

                # Open the Java file
                with open(os.path.join(root, file)) as java_file:

                    # Search for lines containing the command search pattern
                    for line in java_file:
                        if COMMAND_SEARCH_PATTERN in line:

                            # Extract the command name and description
                            name = line.split('(')[1].split(',')[0].strip(' "')
                            description = line.split(',')[1].strip(' "')

                            # Write the command output to the file with a dot in front of the name
                            f.write(f'.{name.ljust(21)}|| {description}\n')

    f.write('</pre>')

print("Finished writing modules and commands to output.txt")
