# Prompt: Generate Tests from Spec Acceptance Criteria

## Context to load

- specs/{{SPEC_FILE}}
- context/conventions.md

## Instructions

Generate tests that directly map to the acceptance criteria in the spec.

Rules:
- **Unit tests** with Mockito for service layer — suffix `*Test` (e.g., `PaymentServiceTest`)
- **Integration tests** for repository/dao layer — suffix `*IT` (e.g., `UserRepositoryIT`)
- Use **JUnit 5** for all tests.
- Use **AssertJ** for assertions (`assertThat(...)`).
- Use **Mockito** for mocking dependencies.
- Test method naming: `should_ExpectedBehavior_When_Condition`
- Each test method name must reference the acceptance criterion it covers.
- Place tests in the same module as the code under test, under `src/test/java/`.
- Package structure mirrors main: `com.praveen.community.<layer>`

Coverage requirements:
- Every acceptance criterion from the spec must have at least one corresponding test.
- Include edge cases identified in the spec.
- Tests must assert behaviour, not just exercise code paths.
- All tests must pass with `mvn test`.

## Spec file

{{SPEC_FILE}}
