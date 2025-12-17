# Hue Hero

[![Java CI with Maven](https://github.com/ColoradoCollege-MathCS/teamA/actions/workflows/maven.yml/badge.svg?branch=main&event=push)](https://github.com/ColoradoCollege-MathCS/teamA/actions/workflows/maven.yml)

Developed by Marcos Arnold, Carolina Ferrer, Flora, and Joshuah Gomez. Team is also known as, "int[] team = {65, 66, 67}; return “team “ + (char)team[0];"!

Hue Hero is a desktop-based color-by-number game designed to provide a calm, creative, and visually engaging puzzle experience.

## Overview

Hue Hero is inspired by classic color-by-number games. Users select a design, follow a numbered color guide, and fill in each pixel to gradually reveal the final artwork. The game focuses on delivering a relaxing and enjoyable experience through intuitive interaction, creative expression, and thoughtful visual design.

## Features

- User accounts to store completed and in-progress templates  
- Interactive painting interface where users click cells to fill with color  
- Main menu system to select templates and adjust settings  
- Difficulty levels based on number of colors and spaces  
- Leaderboard to showcase top scoring users  
- Ability to switch colors at any time while painting  

### Stretch Goals

- Upload custom images to generate new templates  
- Background music during coloring sessions  
- Coloring shapes in addition to individual pixels  

### Adding Templates to the Database
Since this is purely an internal task, there is no way to do it in the GUI; it's handled through a CLI option.

To add a template to the database, use:

```shell
$ java -jar teamA-1.0-SNAPSHOT.jar --add-template <path to template file> --name <template name>
```

Change the jar filename as needed.

The "template file" should be an image no larger than 998x998 pixels. Each pixel in the image will be converted into a cell in the template - there will be no merging of multiple pixels into one cell. Therefore, while one technically can pass images of up to 998x998 pixels, it is recommended to only pass images up to 20x20 or so pixels.
