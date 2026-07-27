using System;
using System.Diagnostics;
using System.IO;
using System.IO.Compression;
using System.Reflection;
using System.Windows.Forms;

internal static class UntiBootstrap
{
    private const string AppVersion = "1.0.0";
    private const string ResourceName = "payload.zip";

    [STAThread]
    private static void Main()
    {
        try
        {
            string root = Path.Combine(
                Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
                "Unti",
                "app-" + AppVersion);
            string exePath = Path.Combine(root, "Unti.exe");
            string marker = Path.Combine(root, ".ready");

            if (!File.Exists(exePath) || !File.Exists(marker))
            {
                if (Directory.Exists(root))
                {
                    try { Directory.Delete(root, true); } catch { /* retry extract */ }
                }
                Directory.CreateDirectory(root);
                ExtractPayload(root);
                File.WriteAllText(marker, AppVersion);
            }

            Process.Start(new ProcessStartInfo
            {
                FileName = exePath,
                WorkingDirectory = root,
                UseShellExecute = true
            });
        }
        catch (Exception ex)
        {
            MessageBox.Show(
                "Failed to start Unti.\n\n" + ex.Message,
                "Unti",
                MessageBoxButtons.OK,
                MessageBoxIcon.Error);
        }
    }

    private static void ExtractPayload(string destDir)
    {
        Assembly asm = Assembly.GetExecutingAssembly();
        using (Stream stream = asm.GetManifestResourceStream(ResourceName))
        {
            if (stream == null)
            {
                throw new InvalidOperationException("埋め込みペイロードが見つかりません。");
            }
            using (var zip = new ZipArchive(stream, ZipArchiveMode.Read))
            {
                foreach (ZipArchiveEntry entry in zip.Entries)
                {
                    if (string.IsNullOrEmpty(entry.FullName))
                    {
                        continue;
                    }
                    string full = Path.GetFullPath(Path.Combine(destDir, entry.FullName));
                    if (!full.StartsWith(Path.GetFullPath(destDir) + Path.DirectorySeparatorChar, StringComparison.OrdinalIgnoreCase)
                        && !full.Equals(Path.GetFullPath(destDir), StringComparison.OrdinalIgnoreCase))
                    {
                        throw new InvalidOperationException("不正なパス: " + entry.FullName);
                    }
                    if (entry.FullName.EndsWith("/") || entry.FullName.EndsWith("\\"))
                    {
                        Directory.CreateDirectory(full);
                        continue;
                    }
                    string parent = Path.GetDirectoryName(full);
                    if (!string.IsNullOrEmpty(parent))
                    {
                        Directory.CreateDirectory(parent);
                    }
                    entry.ExtractToFile(full, true);
                }
            }
        }
    }
}
