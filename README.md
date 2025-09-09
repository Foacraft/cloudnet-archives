# CloudNet Archives

**Automatic file archiving module for CloudNet services**

CloudNet Archives is a CloudNet module that automatically collects and archives specified files (such as logs, crash reports, etc.) when services stop, helping server administrators preserve important debugging information.

## Features

- 🗂️ **Auto-Archive** - Automatically collect specified files when services stop
- 🎯 **Flexible Matching** - Support Glob pattern file matching (e.g., `**/*.log`)
- 📦 **ZIP Compression** - Package all matched files into a single ZIP file
- ⏰ **Timestamp Support** - Custom time formatting for filenames and messages
- 🔧 **Easy Configuration** - Simple YAML configuration file
- 📝 **Detailed Logging** - Show detailed information after archiving completes

## Installation

1. Download the `cloudnet-archives.jar` file
2. Place the file in CloudNet's `modules` directory
3. Restart the CloudNet node
4. The module will automatically create configuration files

## Configuration

The configuration file is located at `modules/cloudnet-archives/config.yml`:

```yaml
# File patterns to archive (supports Glob matching)
includes-files:
  - '**/*.log'           # All log files
  - '**/logs/*.log'      # Log files in logs directory
  - '**/logs/*.gz'       # Compressed log files
  - '**/crash-reports/*.txt'  # Crash reports
  - '**/proxy.log*'      # BungeeCord proxy logs

# Archive storage directory
archive-directory: 'local/archives'

# Archive filename format (supports CloudNet placeholders)
archive-format: '%time%--%node%--%name%--%unique_id%'

# Time format (Java DateTimeFormatter format)
time-format: 'yyMMdd-HHmmss'

# Archive completion message
archive-message: 'CloudService [uniqueId=%unique_id% task=%task% name=%name%] was archived at %path%.'
```

### Configuration Details

#### File Matching Patterns
- `**/*.log` - Match all .log files in subdirectories
- `**/logs/*.log` - Match .log files in logs directories
- `*.txt` - Match .txt files in current directory
- `crash-reports/**` - Match all files in crash-reports directory

#### Placeholder Support

**CloudNet Placeholders** (for `archive-format` and `archive-message`):
- `%name%` - Service name
- `%node%` - Node name
- `%unique_id%` - Unique ID
- `%task%` - Task name
- `%time%` - Formatted time

#### Time Format

Uses Java `DateTimeFormatter` patterns:
- `yyMMdd-HHmmss` → `241209-143052`
- `yyyy-MM-dd HH:mm:ss` → `2024-12-09 14:30:52`
- `yyyy/MM/dd` → `2024/12/09`
- `HH:mm` → `14:30`

## Usage Examples

### Basic Configuration
```yaml
includes-files:
  - '**/*.log'
  - '**/crash-reports/*.txt'
archive-directory: 'archives'
archive-format: '%name%-%time%'
time-format: 'yyMMdd-HHmmss'
```

Generated filename example: `Lobby-1-241209-143052.zip`

### Advanced Configuration
```yaml
includes-files:
  - '**/*.log'
  - '**/logs/*.gz'
  - '**/dumps/*.dmp'
  - '**/crash-reports/**'
archive-directory: 'server-archives/%task%'
archive-format: '%time%_%node%_%name%_%unique_id%'
time-format: 'yyyy-MM-dd_HH-mm-ss'
archive-message: '[ARCHIVE] Service %name% (%unique_id%) archived to %path% at %time%'
```

## How It Works

1. **Listen to Service Events** - Monitor service stop and delete events
2. **File Scanning** - Scan service directories based on configured Glob patterns
3. **Duplicate Removal** - Automatically remove duplicate matched files
4. **Compression** - Package all matched files into a ZIP file
5. **Logging** - Record archiving completion information

## Important Notes

- ⚠️ Archiving is only triggered when services are normally stopped or deleted
- ⚠️ Ensure the `archive-directory` has sufficient disk space
- ⚠️ Glob patterns are case-sensitive
- ⚠️ Empty ZIP files won't be created if no files match

## Frequently Asked Questions

**Q: Why wasn't an archive file created?**
A: Check if the Glob patterns are correct and confirm that matching files exist in the service directory.

**Q: Can I use multiple time formats simultaneously?**
A: No, `time-format` can only set one global format.

**Q: Where are archive files stored?**
A: They're stored in the directory specified by `archive-directory`, relative to the CloudNet root directory.

**Q: What file types are supported?**
A: All file types are supported through Glob pattern matching.

## Version Requirements

- **CloudNet**: 4.0.0-RC14+
- **Java**: 21+
- **Author**: Score2

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.