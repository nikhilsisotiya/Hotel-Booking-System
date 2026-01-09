# AI-Powered Code Auto Review Tool

This tool performs static analysis on Python code to detect code smells, suggest optimizations, auto-generate documentation, and provide AI-based error detection. It also includes a pull request review bot for GitHub.

## Features

- **Code Smell Detection**: Identifies issues like long functions using AST parsing.
- **Optimization Suggestions**: Provides basic optimization tips, e.g., unused variables.
- **Auto-Generate Documentation**: Uses OpenAI's LLM to generate concise docs for code.
- **AI-Based Error Detection**: Integrates LLM for advanced analysis.
- **Pull Request Review Bot**: Automates reviews on GitHub PRs using GitHub Actions.

## Setup

1. Clone or download this repository.
2. Install dependencies: `pip install -r requirements.txt`
3. Set environment variables:
   - `OPENAI_API_KEY`: Your OpenAI API key for LLM features.
   - `GITHUB_TOKEN`: Your GitHub personal access token for PR reviews.

## Usage

### Local Analysis
Run the tool on a Python file:
```
python main.py path/to/your/file.py
```

### GitHub Actions
The `.github/workflows/code-review.yml` file sets up automatic PR reviews. Push this to your GitHub repo and configure secrets for API keys.

## Tech Stack

- Python
- AST Parsing (built-in `ast` module)
- OpenAI API for LLMs
- GitHub API (PyGitHub library)
- GitHub Actions for CI/CD

## Extending the Tool

- Add more code smell detectors in `detect_code_smells`.
- Enhance optimizations with more AST analysis.
- Integrate other LLMs or static analysis tools like pylint.

## Note for New VSCode Users

- Open the project folder in VSCode.
- Use the terminal in VSCode to run commands.
- Install Python extension if needed for better support.
