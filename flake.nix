{
  description = "Development environment for mek-tier-lib (NeoForge 1.21.1)";

  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";

  outputs = { self, nixpkgs }:
    let
      systems = [ "x86_64-linux" "aarch64-linux" ];
      eachSystem = nixpkgs.lib.genAttrs systems;
    in
    {
      devShells = eachSystem (system:
        let
          pkgs = import nixpkgs { inherit system; };
          graphicsLibs = with pkgs; [
            libglvnd
            mesa
            libX11
            libXext
            libXcursor
            libXrandr
            libXxf86vm
            libXi
            libXinerama
            libxkbcommon
            alsa-lib
            libpulseaudio
            flite
          ];
        in
        {
          default = pkgs.mkShell {
            packages = with pkgs; [
              jdk21
              gradle
              git
              xdotool
              imagemagick
              xvfb-run
            ] ++ graphicsLibs;

            JAVA_HOME = "${pkgs.jdk21}";

            shellHook = ''
              # LWJGL/GLFW need libGLX plus Mesa's vendor libraries. On NixOS the
              # active GPU driver is exposed separately under /run/opengl-driver.
              export LD_LIBRARY_PATH="/run/opengl-driver/lib:${pkgs.lib.makeLibraryPath graphicsLibs}''${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}"
            '';
          };
        });
    };
}
