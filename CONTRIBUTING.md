# Contributing to Blockit App

Thank you for considering contributing to Blockit App! This is an open-source digital wellbeing tool, and we welcome contributions from the community.

## How to Contribute

### Reporting Bugs

If you find a bug, please create an issue with:

- **Description:** Clear description of the bug
- **Steps to Reproduce:** Detailed steps to reproduce the issue
- **Expected Behavior:** What you expected to happen
- **Actual Behavior:** What actually happened
- **Environment:** iOS version, device model, Xcode version
- **Screenshots:** If applicable

### Suggesting Features

We love new ideas! Please create an issue with:

- **Feature Description:** Clear description of the feature
- **Use Case:** Why this would be useful
- **Proposed Implementation:** If you have ideas on how to implement it
- **Mockups:** If you have UI designs or sketches

### Pull Requests

1. **Fork the Repository**

   ```bash
   git clone https://github.com/yourusername/blokit-app.git
   cd blokit-app
   ```

2. **Create a Branch**

   ```bash
   git checkout -b feature/your-feature-name
   ```

3. **Make Your Changes**

   - Write clean, well-documented code
   - Follow Swift style guidelines
   - Add comments for complex logic
   - Update documentation if needed

4. **Test Your Changes**

   - Test on physical device (not just simulator)
   - Verify NFC functionality works
   - Check Screen Time blocking works
   - Ensure no crashes or memory leaks

5. **Commit Your Changes**

   ```bash
   git add .
   git commit -m "Add: description of your changes"
   ```

   Use conventional commit messages:

   - `Add:` for new features
   - `Fix:` for bug fixes
   - `Update:` for updates to existing features
   - `Refactor:` for code refactoring
   - `Docs:` for documentation changes

6. **Push and Create PR**
   ```bash
   git push origin feature/your-feature-name
   ```
   Then create a Pull Request on GitHub

### Code Style Guidelines

- Follow Swift API Design Guidelines
- Use SwiftUI best practices
- Keep files under 300 lines when possible
- Use meaningful variable names
- Add docstrings for public methods
- Use `// MARK:` to organize code sections

Example:

```swift
/// Activates a focus mode with app blocking
/// - Parameters:
///   - mode: The BlocMode to activate
///   - selection: Apps/websites to block
func activateMode(_ mode: BlocMode, withSelection selection: FamilyActivitySelection) {
    // Implementation
}
```

## Development Setup

1. **Requirements:**

   - macOS 13+
   - Xcode 15+
   - iPhone 7+ with iOS 16+ (for NFC testing)
   - Apple Developer Account (for Family Controls)

2. **Setup:**

   - Follow SETUP.md for detailed instructions
   - Request Family Controls entitlement from Apple
   - Configure signing with your team

3. **Testing:**
   - Always test on physical device
   - Verify Screen Time blocking
   - Test NFC functionality
   - Check timer accuracy
   - Test data persistence

## Feature Roadmap

### High Priority

- [ ] Multiple NFC tags per mode (lock/unlock pairs)
- [ ] Scheduled modes (auto-activate at specific times)
- [ ] Widget support
- [ ] Better statistics with charts

### Medium Priority

- [ ] Web domain blocking
- [ ] Focus mode integration
- [ ] Siri Shortcuts integration
- [ ] iPad support
- [ ] Dark/light mode toggle

### Low Priority

- [ ] Export session data
- [ ] Shared modes between users
- [ ] Custom app icons
- [ ] Haptic feedback
- [ ] Sound effects

Want to work on something? Comment on the issue or create a new one!

## Project Structure

```
BlockitApp/
├── Models/           # Data structures
├── ViewModels/       # Business logic
├── Views/           # SwiftUI views
├── Services/        # Core functionality
└── Components/      # Reusable UI components
```

See FILE_STRUCTURE.md for detailed architecture.

## Testing Guidelines

- Test on multiple iOS versions when possible
- Verify Screen Time permissions work
- Check NFC reading on different iPhone models
- Test with various app configurations
- Ensure data persists correctly

## Questions?

- Open an issue for questions
- Check existing issues first
- Be respectful and constructive
- Help others when you can

## Code of Conduct

- Be respectful and inclusive
- Welcome newcomers
- Focus on constructive feedback
- No harassment or discrimination
- Keep discussions on-topic

## License

By contributing, you agree that your contributions will be licensed under the MIT License.

---

Thank you for helping make Blockit App better! 🎉
