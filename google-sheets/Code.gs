/**
 * TEAM WORK CRM — Google Sheets lead backup receiver
 * Bind this script to the destination Google Spreadsheet (Extensions > Apps Script).
 * Set BACKUP_SECRET to a long random value, then deploy as Web App:
 * Execute as: Me | Who has access: Anyone
 */
const BACKUP_SECRET = 'REPLACE_WITH_A_LONG_RANDOM_SECRET';

function doPost(e) {
  try {
    const payload = JSON.parse((e && e.postData && e.postData.contents) || '{}');
    if (!BACKUP_SECRET || BACKUP_SECRET.indexOf('REPLACE_') === 0 || payload.token !== BACKUP_SECRET) return json_({ ok: false, error: 'Unauthorized' });
    if (!Array.isArray(payload.leads)) return json_({ ok: false, error: 'Invalid leads payload' });
    const ss = SpreadsheetApp.getActiveSpreadsheet();
    const sheet = ss.getSheetByName('CRM Leads Backup') || ss.insertSheet('CRM Leads Backup');
    const fixed = ['id','name','phone','email','location','address','budget','requirement','status','followUpDate','followUpTime','followUpNotes','assignedTo','source','createdAt','updatedAt'];
    const extra = [...new Set(payload.leads.flatMap(x => Object.keys(x || {})))].filter(k => !fixed.includes(k));
    const headers = [...fixed, ...extra];
    const rows = payload.leads.map(lead => headers.map(key => {
      const value = lead && lead[key];
      return value == null ? '' : (typeof value === 'object' ? JSON.stringify(value) : String(value));
    }));
    sheet.clearContents();
    sheet.getRange(1, 1, 1, headers.length + 1).setValues([['Last Synced', ...headers]]);
    if (rows.length) sheet.getRange(2, 1, rows.length, headers.length + 1).setValues(rows.map(row => [new Date(), ...row]));
    sheet.setFrozenRows(1);
    return json_({ ok: true, count: rows.length, syncedAt: new Date().toISOString() });
  } catch (err) { return json_({ ok: false, error: String(err) }); }
}
function doGet() { return ContentService.createTextOutput('TEAM WORK CRM Sheets backup endpoint is ready.'); }
function json_(obj) { return ContentService.createTextOutput(JSON.stringify(obj)).setMimeType(ContentService.MimeType.JSON); }
