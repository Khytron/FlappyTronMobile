# Global Leaderboard Setup (Firebase Spark — Free Forever)

FlappyTron uses **Firebase Realtime Database** on Google's **free-forever Spark plan** (no credit card required, never pauses from inactivity).

Until you paste your database URL, the leaderboard automatically runs in **local preview mode** on your device so you can test the full UI and upload flow right away.

## Features Enforced Server-Side
- **Unique Usernames (Case-Insensitive):** `/usernames/<lowercaseName>` locks each username to one `playerId` so nobody can copy or impersonate another player's name.
- **Reinstall-Persistent Player ID:** Derived via `SHA-256` from Android's app-scoped `ANDROID_ID` (survives uninstall & reinstall on Android 8.0+ without permissions) so players can't spam duplicate leaderboard entries.
- **Separate Normal & Hard Leaderboards:** `/leaderboard` and `/leaderboard_hard` each enforce non-decreasing scores (you can only replace your own score with a higher one).

## Resetting the Leaderboard
1. Open **Firebase Console → Build → Realtime Database → Data**.
2. Hover over `leaderboard`, `leaderboard_hard`, and `usernames`, and click the red **X (Delete)** icon on each one you want to clear.

## Firebase Realtime Database Rules
Go to **Firebase Console → Build → Realtime Database → Rules**, paste these rules, and click **Publish**:

```json
{
  "rules": {
    "usernames": {
      ".read": true,
      "$nameKey": {
        ".write": "!data.exists() || data.val() === newData.val()",
        ".validate": "$nameKey.matches(/^[a-z0-9]{1,15}$/) && newData.isString() && newData.val().matches(/^[a-f0-9]{32}$/)"
      }
    },
    "leaderboard": {
      ".read": true,
      ".indexOn": ["score"],
      "$playerId": {
        ".write": "newData.exists()",
        ".validate": "newData.hasChildren(['name', 'score', 'updatedAt']) && newData.child('name').isString() && newData.child('name').val().matches(/^[A-Za-z0-9]{1,15}$/) && newData.child('score').isNumber() && newData.child('score').val() > 0 && newData.child('score').val() < 100000 && (!data.exists() || newData.child('score').val() > data.child('score').val()) && newData.child('updatedAt').isNumber() && root.child('usernames').child(newData.child('name').val().toLowerCase()).val() === $playerId"
      }
    },
    "leaderboard_hard": {
      ".read": true,
      ".indexOn": ["score"],
      "$playerId": {
        ".write": "newData.exists()",
        ".validate": "newData.hasChildren(['name', 'score', 'updatedAt']) && newData.child('name').isString() && newData.child('name').val().matches(/^[A-Za-z0-9]{1,15}$/) && newData.child('score').isNumber() && newData.child('score').val() > 0 && newData.child('score').val() < 100000 && (!data.exists() || newData.child('score').val() > data.child('score').val()) && newData.child('updatedAt').isNumber() && root.child('usernames').child(newData.child('name').val().toLowerCase()).val() === $playerId"
      }
    }
  }
}
```

## Database URL in App
Already configured in `app/src/main/res/values/strings.xml` under `firebase_leaderboard_url`.
