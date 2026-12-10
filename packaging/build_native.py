#!/usr/bin/env python3
"""Build a self-contained native package on its own OS using JDK 25+."""
from pathlib import Path
import argparse, os, platform, shutil, subprocess, tempfile

ROOT = Path(__file__).resolve().parents[1]

def run(command, **kwargs):
    print('+', ' '.join(map(str, command)), flush=True)
    subprocess.run(list(map(str, command)), check=True, cwd=ROOT, **kwargs)

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--type', choices=['app-image', 'dmg', 'exe'], required=True)
    parser.add_argument('--maven', default=os.environ.get('MAVEN_EXECUTABLE', 'mvn'))
    parser.add_argument('--repository', default=str(Path.home()/'.m2/repository'))
    args = parser.parse_args()
    system = platform.system()
    if (args.type == 'exe' and system != 'Windows') or (args.type == 'dmg' and system != 'Darwin'):
        parser.error('EXE Windows üzerinde, DMG macOS üzerinde üretilmelidir.')
    repository = Path(args.repository).resolve()
    maven_command = [args.maven, '-B', '-Djava.awt.headless=true', f'-Dmaven.repo.local={repository}', 'clean', 'verify']
    if system == 'Windows':
        # Maven's Windows launcher is a .cmd script, not a PE executable.
        run(['cmd.exe', '/d', '/c', subprocess.list2cmdline(maven_command)])
    else:
        run(maven_command)
    dist = ROOT/'dist'
    dist.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(prefix='kutuphane-build-') as temporary:
        stage = Path(temporary)
        inputs = stage/'input'; inputs.mkdir()
        shutil.copyfile(ROOT/'target/kutuphane-sistemi-1.0-SNAPSHOT.jar', inputs/'kutuphane-sistemi.jar')
        machine = platform.machine().lower()
        classifier = 'win' if system == 'Windows' else ('mac-aarch64' if machine in ('arm64', 'aarch64') else 'mac')
        for module in ('base', 'graphics', 'controls'):
            artifact = f'javafx-{module}-17.0.12-{classifier}.jar'
            source = repository/'org/openjfx'/f'javafx-{module}'/'17.0.12'/artifact
            if not source.is_file(): raise FileNotFoundError('Platform bağımlılığı bulunamadı: '+str(source))
            shutil.copyfile(source, inputs/artifact)
        images = stage/'images'; images.mkdir()
        command = ['jpackage', '--type', 'app-image', '--name', 'KutuphaneSistemi', '--app-version', '1.0.0',
            '--input', inputs, '--main-jar', 'kutuphane-sistemi.jar', '--main-class', 'tr.edu.kutuphane.Main',
            '--dest', images, '--vendor', 'Kutuphane Proje Ekibi', '--description', 'Kutuphane Odunc ve Iade Sistemi',
            '--java-options', '-Dfile.encoding=UTF-8', '--java-options', '--enable-native-access=ALL-UNNAMED']
        if system == 'Darwin': command += ['--mac-package-identifier', 'tr.edu.kutuphane.presentation']
        icon = ROOT/'packaging'/('app.ico' if system == 'Windows' else 'app.icns')
        if icon.is_file(): command += ['--icon', icon]
        run(command)
        image = images/('KutuphaneSistemi.app' if system == 'Darwin' else 'KutuphaneSistemi')
        if system == 'Darwin':
            run(['codesign', '--verify', '--deep', '--strict', image])
            archive = dist/f'KutuphaneSistemi-1.0.0-{machine}-app.zip'
            run(['ditto', '--norsrc', '--noextattr', '-c', '-k', '--keepParent', image, archive])
        else:
            shutil.make_archive(str(dist/'KutuphaneSistemi-1.0.0-x64-portable'), 'zip', images, image.name)
        if args.type == 'app-image':
            print('Taşınabilir uygulama arşivi hazır:', dist)
            return
        command = ['jpackage', '--type', args.type, '--name', 'KutuphaneSistemi', '--app-version', '1.0.0',
            '--app-image', image, '--dest', dist, '--vendor', 'Kutuphane Proje Ekibi']
        if system == 'Windows': command += ['--win-menu', '--win-shortcut', '--win-per-user-install', '--win-dir-chooser']
        run(command)
        generated = dist/('KutuphaneSistemi-1.0.0.exe' if system == 'Windows' else 'KutuphaneSistemi-1.0.0.dmg')
        target = dist/('KutuphaneSistemi-1.0.0-x64.exe' if system == 'Windows' else f'KutuphaneSistemi-1.0.0-{machine}.dmg')
        if generated != target: generated.replace(target)
        print('Kurulum paketi hazır:', target)

if __name__ == '__main__': main()
