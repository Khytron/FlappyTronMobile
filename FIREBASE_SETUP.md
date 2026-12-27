# Global Leaderboard Setup (Firebase Spark — Free Forever)

FlappyTron uses **Firebase Realtime Database** on Google's **free-forever Spark plan** (no credit card required, never pauses from inactivity).

Until you paste your database URL, the leaderboard automatically runs in **local preview mode** on your device so you can test the full UI and Personal Best upload flow right away.

## 2-Minute Setup

1. Go to [https://console.firebase.google.com](https://console.firebase.google.com) and click **Create a project** (e.g. `FlappyTron`, Spark Free plan — you can disable Google Analytics).
2. In the left sidebar, click **Build → Realtime Database → Create Database**.
3. Pick your nearest region and start in **Locked mode** (we'll paste clean rules next).
4. Copy your Database URL at the top of the Data tab — it looks like:
   ```
   https://flappytron-xxxxx-default-rtdb.firebaseio.com
   ```
5. Click the **Rules** tab and paste these rules (validates 1–15 alphanumeric names, positive integer scores, and enables fast top-score queries), then click **Publish**:
   ```json
   {
     "rules": {
       "leaderboard": {
         ".read": true,
         ".indexOn": ["score"],
         "$playerId": {
           ".write": true,
           ".validate": "newData.hasChildren(['name', 'score', 'updatedAt']) && newData.child('name').isString() && newData.child('name').val().matches(/^[A-Za-z0-9]{1,15}$/) && newData.child('score').isNumber() && newData.child('score').val() > 0 && newData.child('score').val() < 100000 && newData.child('updatedAt').isNumber()"
         }
       },
       "leaderboard_hard": {
         ".read": true,
         ".indexOn": ["score"],
         "$playerId": {
           ".write": true,
           ".validate": "newData.hasChildren(['name', 'score', 'updatedAt']) && newData.child('name').isString() && newData.child('name').val().matches(/^[A-Za-z0-9]{1,15}$/) && newData.child('score').isNumber() && newData.child('score').val() > 0 && newData.child('score').val() < 100000 && newData.child('updatedAt').isNumber()"
         }
       }
     }
   }
   ```
6. Open `app/src/main/res/values/strings.xml` and paste your Database URL into `firebase_leaderboard_url`:
   ```xml
   <string name="firebase_leaderboard_url" translatable="false">https://flappytron-xxxxx-default-rtdb.firebaseio.com</string>
   ```
7. Rebuild and run — your Global Leaderboard is now live worldwide! Every time a player sets a new Personal Best and uploads it, their stable `playerId` entry is replaced automatically so each player only has one top entry.
