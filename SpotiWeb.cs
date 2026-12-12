using System;
using System.Diagnostics;
using System.IO;
using System.Windows.Forms;
using Microsoft.Win32;

internal static class SpotiWeb
{
    const string Url = "https://open.spotify.com/";
    const string LoginUrl = "https://accounts.spotify.com/es/login";

    static string FindBrave()
    {
        foreach (var folder in new[] { Environment.SpecialFolder.ProgramFiles,
            Environment.SpecialFolder.ProgramFilesX86, Environment.SpecialFolder.LocalApplicationData })
        {
            var root = Environment.GetFolderPath(folder);
            if (root.Length == 0) continue;
            var path = Path.Combine(root, @"BraveSoftware\Brave-Browser\Application\brave.exe");
            if (File.Exists(path)) return path;
        }
        foreach (var hive in new[] { "HKEY_CURRENT_USER", "HKEY_LOCAL_MACHINE" })
        {
            var value = Registry.GetValue(hive + @"\SOFTWARE\Microsoft\Windows\CurrentVersion\App Paths\brave.exe", "", null) as string;
            if (value == null) continue;
            var path = value.Trim('"');
            if (File.Exists(path)) return path;
        }
        return null;
    }

    [STAThread]
    static int Main(string[] args)
    {
        bool check = args.Length == 1 && args[0] == "--check";
        try
        {
            var brave = FindBrave();
            if (brave == null) throw new FileNotFoundException("No se encontró Brave. Instala Brave para abrir SpotiWeb.");
            var area = Screen.FromPoint(Cursor.Position).WorkingArea;
            int width = Math.Min(900, area.Width);
            int height = Math.Min(640, area.Height);
            var options = String.Format("--app={0} --window-size={1},{2} --window-position={3},{4}",
                Url, width, height, area.Left + (area.Width-width)/2, area.Top + (area.Height-height)/2);
            if ((args.Length == 1 && args[0] == "--login") ||
                (Control.ModifierKeys & Keys.Shift) != 0)
                options = LoginUrl;
            if (check) return 0;
            using (Process.Start(new ProcessStartInfo(brave, options) { UseShellExecute = false })) {}
            return 0;
        }
        catch (Exception error)
        {
            if (!check) MessageBox.Show(error.Message, "SpotiWeb", MessageBoxButtons.OK, MessageBoxIcon.Error);
            return 1;
        }
    }
}
