#!/bin/bash

# ============================================================================
# SIMPLE GITHUB RELEASE SCRIPT
# ============================================================================
# A standalone script to create GitHub releases and upload WAR files
# Just edit the configuration below and run the script!
# ============================================================================

# ==========================
# CONFIGURATION - EDIT THIS!
# ==========================
GITHUB_USERNAME="${GITHUB_USERNAME:?Set the GITHUB_USERNAME environment variable}"
GITHUB_TOKEN="${GITHUB_TOKEN:?Set the GITHUB_TOKEN environment variable (GitHub Personal Access Token)}"
GITHUB_REPO="${GITHUB_REPO:-4OG-Tech/4OG-EHR-Backend}"     # owner/repo; override with GITHUB_REPO env var

# ==========================
# OPTIONAL CONFIGURATION
# ==========================
RELEASE_PREFIX=""                          # Optional: Add prefix to release (e.g., "test-")
AUTO_DETECT_VERSION=true                   # Auto-detect version from WAR files

# ============================================================================
# DO NOT EDIT BELOW THIS LINE UNLESS YOU KNOW WHAT YOU'RE DOING
# ============================================================================

set -e  # Exit on any error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to display usage
show_usage() {
    echo "Usage: $0 [options]"
    echo "Options:"
    echo "  -h, --help     Show this help message"
    echo "  -t, --test     Create a test release (adds 'test-' prefix)"
    echo "  -v VERSION     Specify version manually (e.g., 1.0.0)"
    echo ""
    echo "Configuration:"
    echo "  Edit the script and set:"
    echo "  - GITHUB_USERNAME"
    echo "  - GITHUB_TOKEN" 
    echo "  - GITHUB_REPO"
    exit 0
}

# Parse command line arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        -h|--help)
            show_usage
            ;;
        -t|--test)
            RELEASE_PREFIX="test-"
            echo -e "${YELLOW}Test mode enabled - will create test release${NC}"
            shift
            ;;
        -v)
            VERSION="$2"
            AUTO_DETECT_VERSION=false
            shift 2
            ;;
        *)
            echo -e "${RED}Unknown option: $1${NC}"
            show_usage
            ;;
    esac
done

# Validate configuration
echo -e "${BLUE}🔍 Validating configuration...${NC}"

if [ "$GITHUB_USERNAME" = "your-github-username" ] || [ -z "$GITHUB_USERNAME" ]; then
    echo -e "${RED}❌ Error: Please set GITHUB_USERNAME in the script${NC}"
    echo "Edit this script and replace 'your-github-username' with your actual GitHub username"
    exit 1
fi

if [ "$GITHUB_TOKEN" = "ghp_YOUR_TOKEN_HERE" ] || [ -z "$GITHUB_TOKEN" ]; then
    echo -e "${RED}❌ Error: Please set GITHUB_TOKEN in the script${NC}"
    echo "Edit this script and replace 'ghp_YOUR_TOKEN_HERE' with your GitHub Personal Access Token"
    echo ""
    echo "To create a token:"
    echo "1. Go to https://github.com/settings/tokens"
    echo "2. Click 'Generate new token (classic)'"
    echo "3. Select scopes: repo (all)"
    echo "4. Generate and copy the token"
    exit 1
fi

if [ "$GITHUB_REPO" = "username/repository-name" ] || [ -z "$GITHUB_REPO" ]; then
    echo -e "${RED}❌ Error: Please set GITHUB_REPO in the script${NC}"
    echo "Edit this script and replace 'username/repository-name' with your repo (e.g., 'yogeshahir/Client-Chatbot')"
    exit 1
fi

echo -e "${GREEN}✅ Configuration valid${NC}"

# Check for GitHub CLI
if ! command -v gh &> /dev/null; then
    echo -e "${RED}❌ Error: GitHub CLI (gh) is not installed${NC}"
    echo "Please install it from: https://cli.github.com/"
    echo ""
    echo "Quick install:"
    echo "  Ubuntu/Debian: sudo apt install gh"
    echo "  MacOS: brew install gh"
    echo "  Windows: winget install GitHub.cli"
    exit 1
fi

# Set up GitHub authentication
export GH_TOKEN="$GITHUB_TOKEN"

# Find WAR files
echo -e "${BLUE}🔍 Looking for WAR files...${NC}"

WAR_FILES=()

# Get the directory where this script is located
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
echo -e "${BLUE}  Script location: $SCRIPT_DIR${NC}"

# First, check the script's directory for WAR files
echo -e "${BLUE}  Searching in script directory...${NC}"
while IFS= read -r -d '' file; do
    WAR_FILES+=("$file")
    echo -e "${GREEN}  Found: $(basename "$file") in $(dirname "$file")${NC}"
done < <(find "$SCRIPT_DIR" -maxdepth 1 -name "*.war" -type f -print0 2>/dev/null)

# If no WAR files found in script directory, search subdirectories
if [ ${#WAR_FILES[@]} -eq 0 ]; then
    echo -e "${BLUE}  No WAR files in script directory, searching subdirectories...${NC}"
    while IFS= read -r -d '' file; do
        WAR_FILES+=("$file")
        # REL_PATH=$(realpath --relative-to="$SCRIPT_DIR" "$file")

        REL_PATH=$(python3 -c "import os.path; print(os.path.relpath('$file', '$SCRIPT_DIR'))")
        echo -e "${GREEN}  Found: $(basename "$file") in $REL_PATH${NC}"


        echo -e "${GREEN}  Found: $(basename "$file") in $REL_PATH${NC}"
    done < <(find "$SCRIPT_DIR" -name "*.war" -type f -print0 2>/dev/null)
fi

if [ ${#WAR_FILES[@]} -eq 0 ]; then
    echo -e "${RED}❌ No WAR files found!${NC}"
    echo "Please build your project first:"
    echo "  - Gradle: gradle war or gradle bootWar"
    echo "  - Maven: mvn package"
    exit 1
fi

# Filter and organize WAR files
echo -e "${GREEN}✅ Found ${#WAR_FILES[@]} WAR file(s)${NC}"

if [ ${#WAR_FILES[@]} -gt 1 ]; then
    echo -e "${BLUE}🔍 Multiple WAR files found, applying smart filtering...${NC}"
    
    # Separate arrays for different categories
    FILTERED_WAR_FILES=()
    EXCLUDED_FILES=()
    
    # Find latest version files and exclude test/temp files
    for WAR_FILE in "${WAR_FILES[@]}"; do
        FILE_NAME=$(basename "$WAR_FILE")
        
        # Skip files with test, temp, old, backup, or timestamp patterns
        if [[ "$FILE_NAME" =~ (test|temp|old|backup|[0-9]{8}-[0-9]{6}) ]]; then
            EXCLUDED_FILES+=("$WAR_FILE (excluded: appears to be test/temp file)")
            continue
        fi
        
        # Skip files that are clearly old versions (contain dates or have very low versions like 0.x)
        if [[ "$FILE_NAME" =~ (0\.[0-9]+\.[0-9]+|[0-9]{4}[0-9]{2}[0-9]{2}) ]]; then
            EXCLUDED_FILES+=("$WAR_FILE (excluded: appears to be old/dated version)")
            continue
        fi
        
        FILTERED_WAR_FILES+=("$WAR_FILE")
    done
    
    # If we have multiple files after filtering, try to find latest by version
    if [ ${#FILTERED_WAR_FILES[@]} -gt 1 ]; then
        echo -e "${YELLOW}⚠️  Still have ${#FILTERED_WAR_FILES[@]} WAR files after filtering${NC}"
        
        # Show what will be uploaded
        echo -e "${BLUE}Files to be uploaded:${NC}"
        for i in "${!FILTERED_WAR_FILES[@]}"; do
            FILE_NAME=$(basename "${FILTERED_WAR_FILES[$i]}")
            FILE_SIZE=$(du -h "${FILTERED_WAR_FILES[$i]}" | cut -f1)
            echo -e "${GREEN}  $((i+1)). $FILE_NAME ($FILE_SIZE)${NC}"
        done
        
        # Show excluded files
        if [ ${#EXCLUDED_FILES[@]} -gt 0 ]; then
            echo -e "${YELLOW}Excluded files:${NC}"
            for excluded in "${EXCLUDED_FILES[@]}"; do
                echo -e "${YELLOW}  - $excluded${NC}"
            done
        fi
        
        echo ""
        echo -e "${YELLOW}Do you want to proceed with these ${#FILTERED_WAR_FILES[@]} files?${NC}"
        echo "Options:"
        echo "  y) Yes, upload all listed files"
        echo "  s) Show all files and let me select"
        echo "  n) No, cancel"
        
        read -p "Choice (y/s/n): " -n 1 -r
        echo ""
        
        case $REPLY in
            [Yy])
                WAR_FILES=("${FILTERED_WAR_FILES[@]}")
                ;;
            [Ss])
                echo -e "${BLUE}All found WAR files:${NC}"
                ALL_FILES=("${FILTERED_WAR_FILES[@]}" "${EXCLUDED_FILES[@]}")
                for i in "${!WAR_FILES[@]}"; do
                    FILE_NAME=$(basename "${WAR_FILES[$i]}")
                    FILE_SIZE=$(du -h "${WAR_FILES[$i]}" | cut -f1)
                    echo -e "${GREEN}  $((i+1)). $FILE_NAME ($FILE_SIZE)${NC}"
                done
                
                echo ""
                echo "Enter file numbers to include (e.g., 1 3 4) or 'all' for all files:"
                read -r SELECTION
                
                if [ "$SELECTION" = "all" ]; then
                    # Keep all original files
                    echo -e "${GREEN}Including all files${NC}"
                else
                    # Select specific files
                    SELECTED_FILES=()
                    for num in $SELECTION; do
                        if [[ "$num" =~ ^[0-9]+$ ]] && [ "$num" -ge 1 ] && [ "$num" -le ${#WAR_FILES[@]} ]; then
                            SELECTED_FILES+=("${WAR_FILES[$((num-1))]}")
                        fi
                    done
                    WAR_FILES=("${SELECTED_FILES[@]}")
                    
                    if [ ${#WAR_FILES[@]} -eq 0 ]; then
                        echo -e "${RED}No valid files selected${NC}"
                        exit 1
                    fi
                    echo -e "${GREEN}Selected ${#WAR_FILES[@]} file(s)${NC}"
                fi
                ;;
            [Nn])
                echo -e "${RED}Cancelled by user${NC}"
                exit 1
                ;;
            *)
                echo -e "${RED}Invalid choice${NC}"
                exit 1
                ;;
        esac
    else
        WAR_FILES=("${FILTERED_WAR_FILES[@]}")
        if [ ${#EXCLUDED_FILES[@]} -gt 0 ]; then
            echo -e "${YELLOW}Excluded ${#EXCLUDED_FILES[@]} file(s) (test/temp/old versions)${NC}"
        fi
    fi
    
    echo -e "${GREEN}Final selection: ${#WAR_FILES[@]} file(s) will be uploaded${NC}"
    for WAR_FILE in "${WAR_FILES[@]}"; do
        echo -e "${GREEN}  - $(basename "$WAR_FILE")${NC}"
    done
fi

# Auto-detect version from WAR filename if needed
if [ "$AUTO_DETECT_VERSION" = true ]; then
    # Extract version from first WAR file name
    WAR_NAME=$(basename "${WAR_FILES[0]}")
    # Try to extract version pattern (e.g., 1.0.0, 2.1.3, etc.)
    VERSION=$(echo "$WAR_NAME" | grep -oE '[0-9]+\.[0-9]+\.[0-9]+' | head -1)
    
    if [ -z "$VERSION" ]; then
        echo -e "${YELLOW}⚠️  Could not auto-detect version from WAR filename${NC}"
        echo "Please specify version with -v option (e.g., -v 1.0.0)"
        exit 1
    fi
    echo -e "${GREEN}✅ Auto-detected version: $VERSION${NC}"
fi

# Create release tag and title
TAG_NAME="${RELEASE_PREFIX}v$VERSION"
RELEASE_TITLE="${RELEASE_PREFIX}Release v$VERSION"

echo -e "${BLUE}📦 Creating release: $RELEASE_TITLE${NC}"
echo -e "${BLUE}🏷️  Tag: $TAG_NAME${NC}"

# Check if tag already exists
if git tag -l | grep -q "^$TAG_NAME$"; then
    echo -e "${YELLOW}⚠️  Tag $TAG_NAME already exists${NC}"
    read -p "Delete existing release and recreate? (y/n): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        echo -e "${BLUE}🗑️  Deleting existing release...${NC}"
        gh release delete "$TAG_NAME" --yes --cleanup-tag 2>/dev/null || true
        git tag -d "$TAG_NAME" 2>/dev/null || true
        git push origin --delete "$TAG_NAME" 2>/dev/null || true
    else
        echo -e "${RED}Aborted by user${NC}"
        exit 1
    fi
fi

# Create git tag locally
echo -e "${BLUE}🏷️  Creating git tag...${NC}"
git tag -a "$TAG_NAME" -m "Release $VERSION"

# Push tag to remote
echo -e "${BLUE}⬆️  Pushing tag to GitHub...${NC}"
git push origin "$TAG_NAME"

# Prepare release notes
RELEASE_NOTES="# Release $VERSION

## Build Information
- **Date:** $(date '+%Y-%m-%d %H:%M:%S')
- **Commit:** $(git rev-parse --short HEAD)
- **Branch:** $(git branch --show-current)

## Files Included
"

for WAR_FILE in "${WAR_FILES[@]}"; do
    FILE_SIZE=$(du -h "$WAR_FILE" | cut -f1)
    FILE_NAME=$(basename "$WAR_FILE")
    RELEASE_NOTES+="- **$FILE_NAME** ($FILE_SIZE)"$'\n'
done

RELEASE_NOTES+="
## Recent Changes
$(git log --oneline -5)

---
*Created with health-service-github-release.sh*"

# Create GitHub release
echo -e "${BLUE}📦 Creating GitHub release...${NC}"
gh release create "$TAG_NAME" \
    --title "$RELEASE_TITLE" \
    --notes "$RELEASE_NOTES" \
    --repo "$GITHUB_REPO"

# Upload WAR files
echo -e "${BLUE}⬆️  Uploading WAR files...${NC}"
for WAR_FILE in "${WAR_FILES[@]}"; do
    echo -e "${BLUE}  Uploading: $(basename "$WAR_FILE")...${NC}"
    gh release upload "$TAG_NAME" "$WAR_FILE" --repo "$GITHUB_REPO"
done

# Success!
echo ""
echo -e "${GREEN}═══════════════════════════════════════════════${NC}"
echo -e "${GREEN}✅ Release created successfully!${NC}"
echo -e "${GREEN}═══════════════════════════════════════════════${NC}"
echo -e "${GREEN}📦 Release: $RELEASE_TITLE${NC}"
echo -e "${GREEN}🏷️  Tag: $TAG_NAME${NC}"
echo -e "${GREEN}📁 Files: ${#WAR_FILES[@]} WAR file(s) uploaded${NC}"
echo -e "${GREEN}🔗 URL: https://github.com/$GITHUB_REPO/releases/tag/$TAG_NAME${NC}"
echo -e "${GREEN}═══════════════════════════════════════════════${NC}"

# Cleanup
unset GH_TOKEN

echo ""
echo -e "${BLUE}💡 Tip: To create a test release, run: $0 --test${NC}"
echo -e "${BLUE}💡 Tip: To specify version manually, run: $0 -v 2.0.0${NC}"
