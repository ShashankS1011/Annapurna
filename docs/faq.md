# Backup and Restore FAQ

## Which backup formats can I export?
You can export a ZIP file, a ZIP file with videos, or a JSON file.

## What happens to duplicate recipes during restore?
Recipes that already exist are skipped.

## What is Zip-Slip and how does the app prevent it?
Zip-Slip is an attack where a file name inside a ZIP, such as `../file`, tries to write outside the intended folder. The app only extracts media with safe file names into its own photo and video folders. On Android 14 and above, a ZIP containing `..` paths is rejected completely.

## How is the backup versioned?
The backup JSON has a `version` field. The current version is 3.

## How are photos and videos recovered?
Restore a ZIP backup to get local photos back. To get local videos back, export using the ZIP with videos option. A JSON backup does not contain media files.

## Are there any size limits for ZIP restore?
A ZIP can have up to 500 entries. The limits are 16 MB for the backup JSON, 25 MB per photo and 250 MB per video. Oversized photos or videos are skipped.