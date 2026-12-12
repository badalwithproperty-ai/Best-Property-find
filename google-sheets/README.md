# TEAM WORK CRM — Google Sheets Lead Backup

1. Open/create the destination Google Sheet.
2. Open **Extensions → Apps Script**.
3. Paste the contents of `Code.gs` into the editor.
4. Replace `BACKUP_SECRET` with a long random secret (32+ characters). Keep it private.
5. Choose **Deploy → New deployment → Web app**.
6. Set **Execute as: Me** and **Who has access: Anyone**. Deploy and approve Google's permission prompt.
7. Copy the Web App URL ending in `/exec`.
8. In TEAM WORK CRM → More → Settings → App Settings & Backup, paste the URL and same secret; save.
9. Press **Sync Leads Now** once and verify the **CRM Leads Backup** tab. Later successful cloud saves automatically send the full lead list again.

Supabase remains the live CRM database. The Google Sheet is a secondary backup. Browser no-cors mode cannot read Google's response; verify the first sync in the Sheet.
