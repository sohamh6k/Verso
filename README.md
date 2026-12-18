
# Verso

Verso is a simple desktop diff checker built using Java and Swing. It allows you to compare two pieces of text side by side and highlights any differences between them. 
I started this project because I wanted a small offline alternative to online diff checkers, while also getting some more experience with Java Swing and algorithms.

## Features

- Side by side text comparison
- Line and word level highlighting
- Line numbers
- Synchronised scrolling
- Live comparison
- Swap and clear text
- Import text files and export comparisons
- Keyboard shortcuts
- Dark theme

## Screenshots

### Editor

![Editor](assets/editor.png)

### Comparison

![Comparison](assets/comparison.png)

## How it works

The comparison is done using the Longest Common Subsequence (LCS) algorithm. I used the same algorithm for comparing both lines and individual words.

The project is built using standard Java libraries, so there are no external dependencies.

## Running the project

Make sure you have Java 17 or above installed.

1. Clone this repository.
2. Open the project in IntelliJ IDEA or any other Java IDE.
3. Run `Main.java`.

### Running without an IDE

You can download `Verso.jar` from the Releases section of this repository.
Make sure you have Java 17 or newer installed, then run:

```bash
java -jar Verso.jar
```
No additional dependencies are required.

## Keyboard shortcuts

| Shortcut | Action |
|---|---|
| Ctrl + Enter | Compare text |
| Ctrl + Shift + X | Swap text |
| Ctrl + Shift + L | Clear text |
| Ctrl + O | Open original file |
| Ctrl + Shift + O | Open modified file |
| Ctrl + Shift + S | Export comparison |

## Planned features

There are still a few things that could be improved or added in the future:

- Better performance when comparing large files
- Option to ignore whitespace and capitalisation
- Navigation between differences
- Light theme
- More export formats

For now, the application works best with smaller text files and documents.

## License

MIT License.
