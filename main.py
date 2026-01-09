import ast
import os
try:
    import openai
except ImportError:
    openai = None
try:
    from github import Github
except ImportError:
    Github = None

class CodeReviewer:
    def __init__(self, openai_api_key=None, github_token=None):
        self.openai_api_key = openai_api_key or os.getenv('OPENAI_API_KEY')
        self.github_token = github_token or os.getenv('GITHUB_TOKEN')
        if self.openai_api_key:
            openai.api_key = self.openai_api_key
        self.github = Github(self.github_token) if self.github_token else None

    def analyze_file(self, file_path):
        """Analyze a single Python file for code smells, optimizations, and generate docs."""
        with open(file_path, 'r') as f:
            code = f.read()

        # Parse AST for basic analysis
        tree = ast.parse(code)
        smells = self.detect_code_smells(tree)
        optimizations = self.suggest_optimizations(tree)
        docs = self.generate_docs(code)

        return {
            'file': file_path,
            'code_smells': smells,
            'optimizations': optimizations,
            'documentation': docs
        }

    def detect_code_smells(self, tree):
        """Detect basic code smells using AST."""
        smells = []
        for node in ast.walk(tree):
            if isinstance(node, ast.FunctionDef):
                if len(node.body) > 20:  # Arbitrary threshold for long functions
                    smells.append(f"Function '{node.name}' is too long ({len(node.body)} lines). Consider breaking it down.")
            # Add more smell detections as needed
        return smells

    def suggest_optimizations(self, tree):
        """Suggest basic optimizations."""
        optimizations = []
        # Simple example: detect unused variables (basic check)
        defined_vars = set()
        used_vars = set()

        for node in ast.walk(tree):
            if isinstance(node, ast.Name):
                if isinstance(node.ctx, ast.Store):
                    defined_vars.add(node.id)
                elif isinstance(node.ctx, ast.Load):
                    used_vars.add(node.id)

        unused = defined_vars - used_vars
        if unused:
            optimizations.append(f"Unused variables: {', '.join(unused)}. Consider removing them.")

        return optimizations

    def generate_docs(self, code):
        """Use LLM to generate documentation."""
        if not self.openai_api_key:
            return "LLM not configured. Please set OPENAI_API_KEY."

        prompt = f"Generate concise documentation for the following Python code:\n\n{code}"
        try:
            response = openai.Completion.create(
                engine="text-davinci-003",
                prompt=prompt,
                max_tokens=200
            )
            return response.choices[0].text.strip()
        except Exception as e:
            return f"Error generating docs: {str(e)}"

    def review_pr(self, repo_name, pr_number):
        """Review a pull request using GitHub API."""
        if not self.github:
            return "GitHub token not provided."

        repo = self.github.get_repo(repo_name)
        pr = repo.get_pull(pr_number)
        files = pr.get_files()

        review_comments = []
        for file in files:
            if file.filename.endswith('.py'):
                analysis = self.analyze_file(file.filename)  # Assuming local clone
                review_comments.append(f"Review for {file.filename}:\n{analysis}")

        # Post review (simplified)
        pr.create_review(body='\n\n'.join(review_comments), event='COMMENT')

if __name__ == "__main__":
    import sys
    if len(sys.argv) < 2:
        print("Usage: python main.py <file_path>")
        sys.exit(1)

    reviewer = CodeReviewer()
    result = reviewer.analyze_file(sys.argv[1])
    print("Analysis Result:")
    print(f"File: {result['file']}")
    print(f"Code Smells: {result['code_smells']}")
    print(f"Optimizations: {result['optimizations']}")
    print(f"Documentation: {result['documentation']}")
