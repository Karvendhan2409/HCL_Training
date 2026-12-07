# Assignment 3 - Git Fundamentals and Collaboration

This Java 17/Maven student record application demonstrates basic Git collaboration.

## Application

`StudentRecordRepository` stores students by ID, rejects duplicate IDs, and provides an optional lookup. Run the tests and application from this directory:

```shell
mvn test
mvn package
java -cp target/classes com.example.studentrecords.StudentRecordApp
```

## Git workflow demonstrated

- The application and student-ID lookup feature were committed on `feature/student-search`, then merged into `main`.
- `conflict-demo.txt` was changed to different text on `conflict/left` and `conflict/right`. Merging the second branch produced a conflict on the same line.
- The conflict was resolved by retaining both branch messages in the final file. The resolution and merge were committed.
- The repository was pushed to and pulled from the configured GitHub `origin`.

## Conflict resolution

Both branches changed the `Resolution:` line in `conflict-demo.txt`. During the merge, Git marked that line with conflict markers. The resolution combined the two contributions:

```text
Resolution: retain both branch messages (left + right).
```

The conflict was resolved by editing the file to remove Git's `<<<<<<<`, `=======`, and `>>>>>>>` markers, staging the resolved file, and committing the merge. The operation and branch history are recorded in `terminal-evidence.txt`.

## Reproduce the workflow

```shell
git switch -c feature/student-search
git add .
git commit -m "Add student ID lookup"
git switch main
git merge feature/student-search

git switch -c conflict/left
# Change the Resolution line in conflict-demo.txt, then commit.
git switch main
git merge conflict/left
git switch -c conflict/right
# Change the same Resolution line differently, then commit.
git switch main
git merge conflict/right
# Resolve conflict-demo.txt, then stage and commit the merge.

git push -u origin main
git pull origin main
```

The repository is part of the existing GitHub repository [Karvendhan2409/HCL_Training](https://github.com/Karvendhan2409/HCL_Training).
