PSP Ultra Emulator - ARM 32-bit + 64-bit starter project

Target ABIs:
- armeabi-v7a (32-bit ARM)
- arm64-v8a (64-bit ARM)

Build:
1. Upload the contents of this folder to a GitHub repository.
2. Open Codemagic and connect that repository.
3. Start the workflow named "PSP Ultra Emulator - ARM 32-bit + 64-bit".
4. Download the generated debug APK from Artifacts.

Important limitations:
- This starter project currently contains the Android library UI and ISO/CSO file picker.
- The PPSSPP emulator engine has NOT been integrated yet.
- ABI filters only configure Android packaging targets; they do not create the native emulator engine.
- To run PSP games, the matching PPSSPP native libraries and Android integration must be added for BOTH armeabi-v7a and arm64-v8a.
- No game ROMs are included. Use only game files you are legally entitled to use.
