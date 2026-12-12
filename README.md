# MiniGit - gruppo10

MiniGit is a single-user, local, centralized, multi-branch version control system with a set of simplified Git-like commands.
It is available as a **desktop GUI** (JavaFX, with an embedded command line) and as a standalone **CLI**.

Project developed for the *Laboratorio di Ingegneria del Software 2* module at SUPSI DTI, academic year 2026/2027.

## Features

- Create a new empty repository with a default `main` branch
- Create, switch, merge and delete branches
- Add, remove, list, view and edit text files (editing is GUI only)
- Commit snapshots of changed files
- Save and load repositories to/from the local filesystem or a relational database (PostgreSQL)
- Execute textual commands from the CLI or from the command line embedded in the GUI
- User preferences: language (English, Italian) and persistence layer (filesystem, database)
- Help manual and application credits

Files managed by MiniGit do not exist on the real filesystem: they live in the repository data structure.

## Requirements

- Java 21
- Maven 3
- Docker (only to use the database persistence layer)

## Installation

Clone the repository and build the backend first, then the frontend:

```bash
git clone https://gitlab-edu.supsi.ch/dti-isin/labingsw/labingsw02/20262027/minigit/gruppo10.git
cd gruppo10

cd backend
mvn clean install

cd ../frontend
mvn clean package -Pgui
mvn clean package -Pcli
```

The executable self-contained jars are created in `frontend/target/`:

- `minigit-gui-jar-with-dependencies.jar`
- `minigit-cli-jar-with-dependencies.jar`

### Database (optional)

The database persistence layer uses PostgreSQL in Docker. Start it from the project root:

```bash
docker compose up -d
```

## Usage

```bash
java -jar frontend/target/minigit-gui-jar-with-dependencies.jar   # GUI
java -jar frontend/target/minigit-cli-jar-with-dependencies.jar   # CLI
```

Both clients start with all functionalities disabled: create a new repository or open a saved one to begin.

The CLI prompt shows the open repository and its current branch (e.g. `myrepo(main)> `, `minigit(main)> ` for a new
repository never saved, or `minigit> ` without a repository).
Type `q` or press `Ctrl+D` to quit the CLI.

### CLI menu

The CLI has neither a menu bar nor a tool bar: when it starts, it prints a welcome message followed by its menu,
CLI-only commands that do what the GUI menus do.

| Command | Description |
|---|---|
| `n` | Create a new repository (*File > New repository...*) |
| `o` | Open a saved repository (*File > Open repository...*) |
| `s` | Save the repository (*File > Save repository*); a repository never saved is saved as (`sa`) |
| `sa` | Save the repository with a name (*File > Save repository as...*) |
| `p` | Change the preferences (*Edit > Preferences...*) |
| `a` | Show the application info (*Help > About*) |
| `q` | Quit the application, asking first if there are unsaved changes (*File > Quit*) |

The repository name or path is asked after the command (Q&A 8):

- `o` lists the saved repositories numbered (database): type the number of one, or the name/path of the repository
  (with the file system there is no list, type the path of the JSON file, the `.json` extension can be left out)
- `sa` asks the name of the repository (with the file system a path, e.g. `myrepo` saves `myrepo.json` in the current
  directory); a repository already saved there is overwritten only if you answer `y`, `n` asks another name

Typing nothing goes back to the prompt without opening or saving anything.
To list the commands on the repository (below), type `help`.

### Commands

The commands below are the same in the CLI and in the command line embedded in the GUI. Preferences, about and quit
are not commands: they are in the GUI menus and in the CLI menu above. `ls` and `cat` are offered by both clients,
although the GUI already provides a file manager and a text editor. `help` lists the commands below.

Command names are never translated, their output is.

| Command | Description |
|---|---|
| `touch FILE...` | Add file(s) to the repository (`File '<FILE>' already exists` if the file exists) |
| `rm FILE...` | Remove file(s) from the repository |
| `ls [-l] [FILE...]` | List the files in the repository, or the given ones; `-l` adds the last commit date and `*` if unsaved |
| `cat FILE...` | Show the content of file(s) |
| `commit -m "message" FILE...` | Create a snapshot of the staged changes |
| `branch -l` | List existing branches |
| `branch -s` | Show the current branch status (files to commit) |
| `branch -d BRANCH` | Delete the given branch |
| `checkout BRANCH` | Switch to an existing branch |
| `checkout -b BRANCH` | Create a new branch and switch to it |
| `merge BRANCH` | Merge the given branch into the current one |
| `clear` | Clear the output area of the GUI, or the terminal in the CLI |
| `help` | Show the available commands |

Command feedback:

- a message after every command, e.g. `File 'a.txt' created`, `Commit completed successfully`
- `<command>: command not found` for unknown commands
- `usage: <command synopsis>` for wrong syntax

In the GUI the command line is cleared after each command execution.

Arguments with spaces go between double quotes, e.g. `commit -m "my message" a.txt "my file.txt"`.

Rules:

- switching branch, creating a branch and merging are not possible with uncommitted changes
- a merge never produces conflicts: the files of the current branch are replaced by the ones of the merged branch
- file edits must be saved or discarded before editing another file
- repositories, branches and files cannot be renamed

### Preferences

Preferences are saved as a human-readable file in the user home directory and are applied at the next start (cold reload).

| Key | Values |
|---|---|
| `language` | `en-US`, `it-CH` |
| `persistence` | `filesystem`, `database` |

They are changed in the GUI with *Edit > Preferences...*, in the CLI with `p`: it asks the language and then the persistence,
showing the supported values numbered and the current one marked. Type the number of a value, or nothing to keep the current one;
a wrong answer asks the question again.

## Architecture

- **MVC** with separated `backend` and `frontend` Maven modules
- **Backend**, layered:
    - `application`: `MiniGitControllerFacade`, the single entry point used by the frontend
    - `business`: entities, services and the command interpreter shared by the CLI and the GUI command line
    - `dataaccess`: filesystem and JPA/Hibernate persistence
- **Frontend**: JavaFX GUI (FXML views, models, controllers, commands) and CLI, both sending the command lines to the backend

## Testing

- Unit tests with JUnit and Mockito
- End-to-end GUI tests with TestFX
- Code coverage reports with JaCoCo

```bash
cd backend && mvn clean install
cd ../frontend && mvn clean test
```

Coverage reports are generated in `backend/target/site/jacoco/` and `frontend/target/site/jacoco/`.

## Contributing

### Branches

| Branch | Purpose | Rules |
|---|---|---|
| `main` | Stable, released code | Protected. Only receives merges from `dev` when releasing. No direct push. |
| `dev` | Integration branch, default branch | Protected. Receives merges from work branches through MRs. No direct push. |
| `feature/#<issue>-<short-name>` | New functionality | Created from `dev`, merged back into `dev` |
| `bugfix/#<issue>-<short-name>` | Bug fixes | Created from `dev`, merged back into `dev` |
| `test/#<issue>-<short-name>` | Test-only work | Created from `dev`, merged back into `dev` |
| `docs/#<issue>-<short-name>` | Documentation | Created from `dev`, merged back into `dev` |
| `refactor/#<issue>-<short-name>` | Refactoring without new functionality | Created from `dev`, merged back into `dev` |
| `sprint/NN` | Integration branch of sprint NN | Merged into `dev` through an MR at the end of the sprint |

`<issue>` is the GitLab issue number, `<short-name>` is lowercase with dashes.
Example: `feature/#35-touch-rm-ls`.

### Workflow

1. Pick an issue that is not blocked, assign it to yourself and move it to *Doing*.
2. Update `dev` and create your branch from it:
   ```bash
   git checkout dev
   git pull
   git checkout -b "feature/#35-touch-rm-ls"
   ```
3. Commit often with clear messages that reference the issue:
   ```
   #35 Add touch command to the interpreter
   ```
4. Before opening the MR, update your branch with the latest `dev` and run the tests locally
   (the CI pipeline runs only on `dev`, `main`, `release/*`, `sprint/*` and version tags, not on work branches):
   ```bash
   git fetch
   git merge origin/dev
   cd backend && mvn clean install
   cd ../frontend && mvn clean test
   ```
5. Push the branch and open a merge request towards `dev`. The default MR template is applied automatically:
   fill in the description and the checklist and write `Closes #N` for the issue.
6. At least one other team member reviews the MR. Discussions must be resolved before merging.
7. After the merge, delete the work branch and check that the pipeline on `dev` is green.

### Releases

1. Open an MR from `dev` to `main`.
2. After the merge, create a tag `vX.Y` on `main` (e.g. `v1.0`). The pipeline builds the GUI and CLI jars and publishes them as artifacts.

### Rules

- Never push directly to `main` or `dev`.
- One issue per branch, one branch per MR. Keep MRs small.
- Do not merge your own MR without a review.
- Do not merge an MR if the tests fail locally or the pipeline on `dev` is red.
- Every user-visible text goes in `messages_en.properties` and `messages_it.properties`.
- The frontend talks to the backend only through `MiniGitControllerFacade`.

## Authors

- Matteo Maruca
- Andrea Pezzolla
- Giovanni Davide Russo

## Project status

In development. 