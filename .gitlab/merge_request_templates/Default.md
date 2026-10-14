## Description

<!-- What does this MR do and why? Keep it short. -->

## Related issue

Closes #

<!-- Use "Closes #N" for every issue this MR completes (the issue is closed automatically when merged into the default branch).
     Use "Related to #N" for issues that are only partially addressed. -->

## How to test

<!-- Steps the reviewer can follow to check the change (GUI actions, CLI commands, ...). -->

1.

## Screenshots

<!-- GUI changes only: before / after. Delete this section otherwise. -->

## Checklist

- [ ] The MR targets `dev` (only `dev` → `main` for releases)
- [ ] The branch name follows the convention (`feature/<issue>-<short-name>`, `bugfix/<issue>-<short-name>`, ...)
- [ ] Code follows the architecture (layered backend, MVC frontend, backend reached only through `MiniGitControllerFacadeTest`)
- [ ] Unit tests added/updated (JUnit + Mockito)
- [ ] E2E tests added/updated if the GUI changed (TestFX)
- [ ] All tests pass locally (`mvn clean install` in `backend`, `mvn clean test` in `frontend`)
- [ ] JaCoCo coverage checked, no relevant new code left untested
- [ ] All user-visible texts are translated (`messages_en` and `messages_it`)
- [ ] No debug output (`System.out.println`) or commented-out code left
- [ ] Reviewed and approved by at least one other team member

/assign me