# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## About this project

This is a for-fun hobby project, not production/commercial work — favor clarity and learning over speed or polish.

The user is not very proficient with Java and wants to understand what the code being written actually does. When writing or changing code here:

- Go slowly — prefer smaller, incremental changes over large sweeping ones so each step is easy to follow.
- Explain what the code does and why, in plain language, alongside the change (not just a terse diff).
- Favor straightforward, readable code over clever/idiomatic-but-dense Java patterns when both are reasonable options.

## Reference: hytale-shared-source

This project is a sibling of `../hytale-shared-source/` in the wider workspace, the official "Hytale Shared Source" repo. Its `HytaleServer/` folder contains the actual Java source for the Hytale server that this plugin's API (`JavaPlugin`, `World`, events, packets, etc.) is compiled against. When explaining or looking up what a Hytale server class or method actually does, prefer checking the real implementation there over guessing from usage in this plugin alone.

**Never copy code or files from `hytale-shared-source` into this repo, and never commit it here.** It's licensed reference material only — this repo is public, and `hytale-shared-source` is not ours to redistribute. `.gitignore` already excludes a `hytale-shared-source/` folder defensively in case one ever ends up nested inside this repo.
