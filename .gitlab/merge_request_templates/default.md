# Merge Request Review
## Tests
- *(All tests should be run and pass locally before requesting merge)*
- [ ] Appropriate integration tests
- [ ] Appropriate unit tests
- [ ] Bug manual testing has been performed and documented by reviewer
- [ ] Bug manual testing has been performed and documented by reviewee [SELF]
- [ ] Edge cases have been considered and tested
- [ ] Regression check - feature doesn't break existing functionality

## Acceptance Criteria
- *(Read the user stories AC upon reviewing merge)*
- [ ] Relevant ACs have been identified, PO clarified and understood by reviewer
- [ ] Relevant ACs have been identified, PO clarified and understood by reviewee [SELF]
- [ ] AC manual testing have been performed and documented by reviewee [SELF]
- [ ] AC manual testing have been performed and documented by reviewer
- [ ] Appropriate cucumber tests

## Non-Functional Requirements
- [ ] NFR 1. Appropriate amount of sensical data
  (including user accounts to show all functionality works)
- [ ] NFR 2. Product maintains consistent and accessible look and feel:
  - [ ] a. Colours and fonts are consistent across pages, including colours of buttons.
  - [ ] b. App is responsive to different screen sizes.
  - [ ] c. App offers consistent user experience - (menus, buttons, links, input fields... ).
- [ ] NFR 3. Product is both user-friendly and fool-proof:
  - [ ] a. Users must be supported in their tasks by explicitly highlighting all errors or fields that are invalid.
  - [ ] b. Input mistakes entries/work-done must not be cleared (except for passwords).
- [ ] NFR 4. Product accepts all valid characters, included accentuated letters such as macrons (e.g., Māori, Müller, ...).
- [ ] NFR 5. Appropriate interaction with any highlightable element on the page (e.g., text fields, button)
  - [ ] a. Pressing tab must move the user to the next element in an ordered manner.

## Code Smells
- *(Todos are acceptable if relevant for future implementation of tasks)*
- [ ] No unused imports, functions, classes, etc
- [ ] No functions longer than 30 lines
- [ ] Appropriate comments and sufficient javadoc
- [ ] No console/debugging output
- [ ] Minimal repeated code
- [ ] Consistent naming conventions (refer to template 'team coding conventions')
- [ ] Appropriate whitespace
- [ ] Appropriate functionality is modularized
- [ ] Code is readable and understandable

## Feature
- [ ] The merge is reviewed by someone experienced or familiar with the feature
- [ ] The merge is reviewed briefly by 'fresh eyes'
- [ ] The branch is up to date with the main-dev branch
- [ ] The merged feature is fully implemented
- [ ] Auto-merge is set or pipeline has passed
- [ ] Scrum board task has been moved into 'under-review'

## Final Check
*(Reviewee section once request is ***approved***)*
- As the reviewee, I have:
  - [ ] Resolved merge conflicts with latest version of target branch [SELF]
  - [ ] Checked all checkboxes are marked [SELF]
  - [ ] Read and understood the feedback from my reviewers [SELF]
  - [ ] Logged the relevant time spent on this feature [SELF]
  - [ ] Checked reviewers have logged their time reviewing and manual testing this feature [SELF]
  - [ ] Merged my owned request into target branch or have closed request [SELF]
  - [ ] Moved my own scrumboard task to done [SELF]