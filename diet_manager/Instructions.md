1. Work in your own branch, we merge later, so incase of conflicts you don't lose code
2. Follow given commit style if possible, else lite
    1. `feat`: implementing a new feature
    2. `fix`: fixing something that didn't work initially
    3. `update`: add new functionality to a pre-existing feature
    4. `refactor`: changing style of writing code
    5. `docs`: adding comments/documentation
3. Remove the `.gitkeep` file from the directories when you start working and add files to the directories
4. Comment and document all code

---
Test the code with `cargo test -- --test-threads=1` 
Before testing the code, run `cargo clean` to clear up the cache and build files
To run the code: `cargo run`