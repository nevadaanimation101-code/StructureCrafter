STRUCTURE CRAFTER - NeoForge 1.21.1

COMMANDS
  /structure list
  /structure spawn castle
  /structure spawn dungeon
  /structure spawn wizard_tower
  /structure spawn arena
  /structure spawn village_house
  /structure spawn sky_island
  /structure spawn pyramid
  /structure spawn lighthouse

BUILD WITHOUT INSTALLING GRADLE ON YOUR PC
This project includes a GitHub Actions workflow that builds the mod online.
You do not need to install Gradle or Java on your computer for this method.

1. Sign in to GitHub and create a new repository (a free account is fine).
2. Extract this ZIP on your computer.
3. Open the new repository on GitHub and choose Add file > Upload files.
4. Upload the CONTENTS of the StructureCrafter folder, including the hidden
   .github folder. The .github/workflows/build.yml file is required.
5. Commit the uploaded files to the main branch.
6. Open the repository's Actions tab and select "Build Structure Crafter".
7. Wait for the workflow to finish with a green check mark.
8. Open the completed workflow run. At the bottom, download the artifact named
   "StructureCrafter-NeoForge-1.21.1".
9. Open the downloaded artifact ZIP. Inside is the mod JAR.
10. Put the JAR in the mods folder of your Minecraft 1.21.1 NeoForge profile.

If the Actions tab is disabled, open the repository Settings > Actions > General
and allow actions, then run the workflow again.

LOCAL BUILD (OPTIONAL)
If you ever want to build locally, use Java 21 and Gradle 8.10.2, then run:
  gradle build
The JAR will be in build/libs/.

NOTE
The online workflow still uses Gradle on GitHub's computer, but you do not need
to install or run Gradle yourself. The project has not been tested in-game here.
Back up your world before testing structures.
