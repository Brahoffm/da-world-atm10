# Da World Inc. player pack installer
# Adds everything a player needs to join the Da World Inc. ATM10 server:
#   - the Da World: Hollow Void mod (the Hollow Merchant, the rift bosses, the Void Ingot)
#   - the Da World: Vault mod (the banks) Starwrought (the machines) and IronStar Industries (rigs, metals and the three giants)
#   - Star Touched (alien ships, the Rift Forge and star-touched weapons)
#   - Starhold (silos, drums, shuttle docks and conveyors)
#   - the villager job files (kubejs/startup_scripts/dw_villagers.js + textures and names)
#   - the Da World title and loading screens (the Esc menu, the Da World Menu and its ; key are in the mod)
#   - the required extra mods, downloaded from CurseForge (Lucky Block 0.5.0 only exists on Modrinth)
#     and checked against the exact files the server runs (SHA-512)
#   - config/daworld/pack_version.txt, so the game can tell players when a newer pack is out
#   - optionally, two client-only mods (mob health bars, hotbar durability)
# Older versions of these same mods are moved to a backup folder, never deleted.

param(
    [string]$InstancePath = '',
    [switch]$Optional,
    [switch]$NoOptional,
    [switch]$NoPause
)

# The pack version this installer brings. The game compares it with the newest GitHub release and says when it's out of date.
$PackVersion = '2.12.1'

$ErrorActionPreference = 'Stop'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$here = Split-Path -Parent $MyInvocation.MyCommand.Path

$required = @(
    @{ Name = 'Da World: Hollow Void 1.3.1 (the menus, the Hollow Merchant, the rift bosses)'; Prefix = 'dwquests-'; File = 'dwquests-1.3.1.jar';
       Url = 'https://github.com/Brahoffm/da-world-atm10/releases/download/v2.11/dwquests-1.3.1.jar';
       Sha512 = '61302fbbb917b45c6517f3759de1f8746d7c72f5402374c7de712e97c3fa795d850130b9781a5f476e92e0811e634fb1e97506530491e7fef63934d2d4d6daca' },
    @{ Name = 'Starwrought 1.2.0 (machines, singularities and cosmic gear)'; Prefix = 'starwrought-'; File = 'starwrought-1.2.0.jar';
       Url = 'https://github.com/Brahoffm/da-world-atm10/releases/download/v2.11/starwrought-1.2.0.jar';
       Sha512 = '1411f386802f9bd8e5e6553297f9f7c6b68ca94bc5114fdfdfa97703409009ddc9d0e393bb228f6437663bc81136732b6ff7e2fa08f4b1af7f3ab13d673f410f' },
    @{ Name = 'IronStar Industries 0.5.1 (drilling, own metals, reactors, the three giants and the lost islands)'; Prefix = 'ironstar-'; File = 'ironstar-0.5.1.jar';
       Url = 'https://github.com/Brahoffm/da-world-atm10/releases/download/v2.12.1/ironstar-0.5.1.jar';
       Sha512 = '96d5041d0ad28b52565363d1e9a0d8850c0c79b30b95bef107fe3f00b4381b992a385cc02d815e81b98de61d742872d15ba0d254c3e363908067e0e770cdde67' },
    @{ Name = 'Star Touched 0.2.1 (alien ships, the Rift Forge and star-touched weapons)'; Prefix = 'startouched-'; File = 'startouched-0.2.1.jar';
       Url = 'https://github.com/Brahoffm/da-world-atm10/releases/download/v2.12.1/startouched-0.2.1.jar';
       Sha512 = 'ff76359873afbe2b8a9815e3ea213941d3553de527ec91b9ac91f58bce35385ba27758a041b5168559195b387aac7ab5b4d598fab3b50b9764398c55ea6660fe' },
    @{ Name = 'Starhold 0.2.1 (silos, drums, shuttle docks and conveyors)'; Prefix = 'starhold-'; File = 'starhold-0.2.1.jar';
       Url = 'https://github.com/Brahoffm/da-world-atm10/releases/download/v2.11/starhold-0.2.1.jar';
       Sha512 = '8ecdaa85a76822179b987a56ced9598bac5c19ccbaacd922422645451e2f93536914fdf3736d25a7080ac1317a76a2f9b6d8414b28e8552f05d69bc68087cf2f' },
    @{ Name = 'Da World: The Vault 1.0.0 (Nyx, Orion and the banks)'; Prefix = 'dwvault-'; File = 'dwvault-1.0.0.jar';
       Url = 'https://github.com/Brahoffm/da-world-atm10/releases/download/v2.2/dwvault-1.0.0.jar';
       Sha512 = '28443bdd155b15be2ec1fe9b9a984d4adfce5b53d0c556a82b14237c17c67f48b565c35029b5f39d1d7db4133e1c870920adaefee3247b0d21091f720708d4f1' },
    @{ Name = 'Create Slice & Dice 4.3.4'; Prefix = 'sliceanddice-'; File = 'sliceanddice-4.3.4-neoforge.jar';
       Url = 'https://mediafilez.forgecdn.net/files/8929/365/sliceanddice-4.3.4-neoforge.jar';
       Sha512 = '18fc9c70d2958ad6a0e7106ca2a5659d664fe9d5001a02afbd0c7d6980749764fcd90203abb2b9c6d7b1c8e564e421be04dfca1aeb25974371d7deeabf4b96a3' },
    @{ Name = "Pufferfish's Skills 0.19.2"; Prefix = 'puffish_skills-'; File = 'puffish_skills-0.19.2-1.21-neoforge.jar';
       Url = 'https://mediafilez.forgecdn.net/files/9101/377/puffish_skills-0.19.2-1.21-neoforge.jar';
       Sha512 = '0dd07a6ca391ce00975f5b6c147cd993ce83d4ab3dde634885bc124f2d7fdfdcb631425539e2dbfdf7e0925795737c27bd4560aa5a6940ac0547dbd72c130b7f' },
    @{ Name = "Pufferfish's Attributes 0.8.4"; Prefix = 'puffish_attributes-'; File = 'puffish_attributes-0.8.4-1.21-neoforge.jar';
       Url = 'https://mediafilez.forgecdn.net/files/9780/58/puffish_attributes-0.8.4-1.21-neoforge.jar';
       Sha512 = 'cbf9c8445238f2cb60b5949708ff30e903f2192e54944f0401bbf62518ee451d9707909fb2a9a5345008d51c5c6038e988b9b22039670b6f4ba6695b6396abc0' },
    @{ Name = 'Lucky Block 0.5.0'; Prefix = 'luckyblock-'; File = 'luckyblock-1.21.1-neoforge-0.5.0.jar';
       Url = 'https://cdn.modrinth.com/data/dfJwo3Hl/versions/cQF2zm3h/luckyblock-1.21.1-neoforge-0.5.0.jar';
       Sha512 = 'a4432527c11f98189ac483aa787ac97eb66a8a748213470feb797ba55f6d5a04a8fb7c0943b3b6da98d9e9f2bfb13cb65054227baabf82a7b2d2fc6034f47305' }
)
$optionalMods = @(
    @{ Name = 'ToroHealth Continued (mob health bars)'; Prefix = 'torohealth-continued-'; File = 'torohealth-continued-neoforge-1.21.1-1.4.0-beta.jar';
       Url = 'https://mediafilez.forgecdn.net/files/7488/493/torohealth-continued-neoforge-1.21.1-1.4.0-beta.jar';
       Sha512 = '672955474b0523aeeac3e9b98065de74fa5d7cdcfd871111b48f44372279f299b094de353a6e2b302926302455cb4ba8935309eedfbf56e8f27ef53996f428ee' },
    @{ Name = 'DurabilityDisplay (hotbar durability %)'; Prefix = 'duradisplay-'; File = 'duradisplay-1.21.1-NeoForge-2.1.1.jar';
       Url = 'https://mediafilez.forgecdn.net/files/8275/331/duradisplay-1.21.1-NeoForge-2.1.1.jar';
       Sha512 = '1554411ae324cc3b197cd0336b2098cfffcb11048f28f9ca108e52d6bb091302e1f91e7b310361e62aa882c97a005c6c2b70e2caa9947ce15e73cab6073366a5' }
)

function Get-Sha512($path) { (Get-FileHash -Algorithm SHA512 -LiteralPath $path).Hash.ToLower() }

function Find-Instance {
    $root = Join-Path $env:USERPROFILE 'curseforge\minecraft\Instances'
    $found = @()
    if (Test-Path -LiteralPath $root) {
        $found = @(Get-ChildItem -LiteralPath $root -Directory | Where-Object {
            ($_.Name -like '*All the Mods 10*' -or $_.Name -like '*ATM10*') -and (Test-Path -LiteralPath (Join-Path $_.FullName 'mods'))
        })
    }
    if ($found.Count -eq 1) {
        Write-Host ('Found your ATM10 install: ' + $found[0].Name)
        $ok = Read-Host 'Install into this one? (Y/n)'
        if ($ok -eq '' -or $ok -match '^[Yy]') { return $found[0].FullName }
    } elseif ($found.Count -gt 1) {
        Write-Host 'Found more than one ATM10 install. Which one do you play on?'
        for ($i = 0; $i -lt $found.Count; $i++) { Write-Host ('  ' + ($i + 1) + ') ' + $found[$i].Name) }
        $pick = Read-Host ('Type a number (1-' + $found.Count + '), or press Enter to type a folder yourself')
        $n = 0
        if ([int]::TryParse($pick, [ref]$n) -and $n -ge 1 -and $n -le $found.Count) { return $found[$n - 1].FullName }
    } else {
        Write-Host 'Could not find an ATM10 install in the usual CurseForge folder.'
    }
    Write-Host 'In CurseForge, right-click All the Mods 10 and choose Open Folder, then copy that folder path.'
    return (Read-Host 'Paste the folder path here').Trim('"', ' ')
}

function Install-Mod($mod, $modsDir, $backupDir) {
    $dest = Join-Path $modsDir $mod.File
    # Move any other version of the same mod out of the way, so two copies never load together.
    Get-ChildItem -LiteralPath $modsDir -File | Where-Object { $_.Name -like ($mod.Prefix + '*') -and $_.Name -ne $mod.File } | ForEach-Object {
        if (-not (Test-Path -LiteralPath $backupDir)) { New-Item -ItemType Directory -Path $backupDir | Out-Null }
        Move-Item -LiteralPath $_.FullName -Destination (Join-Path $backupDir $_.Name) -Force
        Write-Host ('  moved old version to backup: ' + $_.Name) -ForegroundColor Yellow
    }
    if ((Test-Path -LiteralPath $dest) -and ((Get-Sha512 $dest) -eq $mod.Sha512)) { Write-Host ('  already installed: ' + $mod.Name) -ForegroundColor Green; return }
    $tmp = $dest + '.download'
    Write-Host ('  downloading ' + $mod.Name + ' ...')
    Invoke-WebRequest -Uri $mod.Url -OutFile $tmp -UseBasicParsing -UserAgent 'DaWorld-PlayerPack'
    if ((Get-Sha512 $tmp) -ne $mod.Sha512) {
        Remove-Item -LiteralPath $tmp -Force
        throw ('The download of ' + $mod.Name + ' does not match the server''s copy, so it was not installed.')
    }
    Move-Item -LiteralPath $tmp -Destination $dest -Force
    Write-Host ('  installed: ' + $mod.Name) -ForegroundColor Green
}

try {
    Write-Host ''
    Write-Host '=== Da World Inc. player pack ===' -ForegroundColor Cyan
    Write-Host 'Close Minecraft before continuing.'
    Write-Host ''

    if ($InstancePath -eq '') { $InstancePath = Find-Instance }
    $modsDir = Join-Path $InstancePath 'mods'
    if (-not (Test-Path -LiteralPath $modsDir)) { throw ('That folder has no mods folder in it: ' + $InstancePath) }
    $backupDir = Join-Path $InstancePath 'mods_backup_daworld'

    Write-Host ''
    Write-Host 'Adding the villager files...'
    $payload = Join-Path $here 'kubejs'
    Get-ChildItem -LiteralPath $payload -Recurse -File | ForEach-Object {
        $rel = $_.FullName.Substring($payload.Length).TrimStart('\')
        $target = Join-Path (Join-Path $InstancePath 'kubejs') $rel
        $dir = Split-Path -Parent $target
        if (-not (Test-Path -LiteralPath $dir)) { New-Item -ItemType Directory -Path $dir -Force | Out-Null }
        Copy-Item -LiteralPath $_.FullName -Destination $target -Force
    }
    Write-Host '  done: kubejs\startup_scripts\dw_villagers.js' -ForegroundColor Green
    # v2.0: the Void Scythe, Void Ingot, Hollow Mark and Emptiness now come from the Hollow Void mod. Their old KubeJS
    # models and textures would cover the mod's own, so take them out of earlier installs.
    $kjItems = Join-Path $InstancePath 'kubejs\assets\dwquests'
    @('models\item\void_scythe.json', 'models\item\void_scythe_3d.json', 'textures\item\emptiness.png', 'textures\item\hollow_mark.png', 'textures\item\void_ingot.png') | ForEach-Object {
        $f = Join-Path $kjItems $_
        if (Test-Path -LiteralPath $f) { Remove-Item -LiteralPath $f -Force }
    }
    $tex = Join-Path $kjItems 'textures\item'
    if (Test-Path -LiteralPath $tex) { Get-ChildItem -LiteralPath $tex -File -Filter 'void_scythe*' | Remove-Item -Force }
    # v2.1: the ; key and the Da World Menu now come from the mod, so the old KubeJS key script goes
    foreach ($f in @('kubejs\client_scripts\dw_keys.js', 'kubejs\startup_scripts\dw_keys.js')) {
        $old = Join-Path $InstancePath $f
        if (Test-Path -LiteralPath $old) { Remove-Item -LiteralPath $old -Force }
    }

    Write-Host ''
    Write-Host 'Adding the Da World menus (title screen, loading screen, Esc menu)...'
    $fm = Join-Path $InstancePath 'config\fancymenu'
    $cfg = Join-Path $here 'config\fancymenu'
    if ((Test-Path -LiteralPath $fm) -and (Test-Path -LiteralPath $cfg)) {
        # ATM10's own title and loading layouts are moved to a backup (not deleted), so the two don't stack
        $bk = Join-Path $backupDir 'fancymenu_atm10'
        foreach ($f in @('customization\title_screen_layout.txt', 'customization\drippy_loading_overlay_layout.txt')) {
            $src = Join-Path $fm $f
            if (Test-Path -LiteralPath $src) {
                if (-not (Test-Path -LiteralPath $bk)) { New-Item -ItemType Directory -Path $bk -Force | Out-Null }
                Move-Item -LiteralPath $src -Destination (Join-Path $bk (Split-Path -Leaf $f)) -Force
            }
        }
        Get-ChildItem -LiteralPath $cfg -Recurse -File | ForEach-Object {
            $rel = $_.FullName.Substring($cfg.Length).TrimStart('\')
            $target = Join-Path $fm $rel
            $dir = Split-Path -Parent $target
            if (-not (Test-Path -LiteralPath $dir)) { New-Item -ItemType Directory -Path $dir -Force | Out-Null }
            Copy-Item -LiteralPath $_.FullName -Destination $target -Force
        }
        $menus = Join-Path $fm 'customizablemenus.txt'
        if ((Test-Path -LiteralPath $menus) -and -not (Select-String -LiteralPath $menus -SimpleMatch 'net.minecraft.client.gui.screens.PauseScreen' -Quiet)) {
            Add-Content -LiteralPath $menus -Value "`nnet.minecraft.client.gui.screens.PauseScreen {`n}"
        }
        # keep ATM10's menu background off the Esc menu, so the world still shows behind it
        $uni = Join-Path $fm 'customization\universal_layout.txt'
        if ((Test-Path -LiteralPath $uni) -and -not (Select-String -LiteralPath $uni -SimpleMatch 'universal_layout_blacklist' -Quiet)) {
            $text = Get-Content -LiteralPath $uni -Raw
            $text = $text -replace '(?m)^(\s*layout_index = 0)\r?$', ('$1' + "`n  universal_layout_blacklist = net.minecraft.client.gui.screens.PauseScreen;pause_screen;")
            Set-Content -LiteralPath $uni -Value $text -NoNewline
        }
        Write-Host '  done: Da World title screen, loading screen and Esc menu' -ForegroundColor Green
    } else {
        Write-Host '  skipped: FancyMenu not found in this install' -ForegroundColor Yellow
    }

    Write-Host ''
    Write-Host 'Adding the required mods...'
    foreach ($m in $required) { Install-Mod $m $modsDir $backupDir }

    $wantOptional = $Optional
    if (-not $Optional -and -not $NoOptional) {
        Write-Host ''
        Write-Host 'Optional, only changes what you see:'
        foreach ($m in $optionalMods) { Write-Host ('  - ' + $m.Name) }
        $ans = Read-Host 'Add these too? (y/N)'
        $wantOptional = ($ans -match '^[Yy]')
    }
    if ($wantOptional) { foreach ($m in $optionalMods) { Install-Mod $m $modsDir $backupDir } }

    $dwConfig = Join-Path $InstancePath 'config\daworld'
    New-Item -ItemType Directory -Force -Path $dwConfig | Out-Null
    Set-Content -LiteralPath (Join-Path $dwConfig 'pack_version.txt') -Value $PackVersion -NoNewline -Encoding ascii
    Write-Host ''
    Write-Host ('All set! Player pack v' + $PackVersion + ' is installed. Launch Minecraft and join Da World Inc.') -ForegroundColor Cyan
} catch {
    Write-Host ''
    Write-Host ('Something went wrong: ' + $_.Exception.Message) -ForegroundColor Red
    Write-Host 'Nothing was deleted. Send a screenshot of this window to the server owner.'
}
if (-not $NoPause) { Write-Host ''; Read-Host 'Press Enter to close' | Out-Null }
