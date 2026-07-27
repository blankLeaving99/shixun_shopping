# Project Instructions

## Parallel Agent Execution Rule

When the user asks to scan all code, analyze the codebase, or perform any multi-step task, ALWAYS use 8 parallel agents to maximize throughput.

### When to apply this rule:
- "Scan all code" / "搜索全部代码" / "扫描代码"
- "Analyze the codebase" / "分析代码库"
- Any task that involves multiple independent subtasks
- Code review across multiple files
- Large-scale refactoring or search operations

### How to execute:
1. Break the work into 8 independent chunks (e.g., by directory, module, or file group)
2. Spawn 8 subagents via the `actor` tool, each handling one chunk
3. Collect and synthesize results from all 8 agents

### Example pattern:
```
# Split work into 8 parallel subagents
actor({ operation: { action: "run", subagent_type: "explore", description: "Scan chunk 1", prompt: "..." } })
actor({ operation: { action: "run", subagent_type: "explore", description: "Scan chunk 2", prompt: "..." } })
... (up to 8)
```
