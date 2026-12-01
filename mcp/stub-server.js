#!/usr/bin/env node
/**
 * Minimal MCP stub server for local development and integration tests.
 *
 * Usage:
 *   node mcp/stub-server.js [port]      (default port: 3000)
 *
 * Routes:
 *   GET /rules/:id   — returns the rules JSON for the given identifier
 *
 * Rules files are looked up in src/main/resources/sample-rules/<id>.json.
 * If not found, a 404 JSON response is returned.
 *
 * Setup:
 *   # No dependencies — uses only Node.js built-ins (requires Node 18+)
 *   node mcp/stub-server.js
 *
 * Then run policy-dq with:
 *   java -jar target/policy-dq-*.jar validate \
 *       --data src/main/resources/sample-data/customers-invalid.csv \
 *       --rules mcp:customer-rules
 */

const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = parseInt(process.argv[2] || '3000', 10);
const RULES_DIR = path.join(__dirname, '..', 'src', 'main', 'resources', 'sample-rules');

const server = http.createServer((req, res) => {
  const match = req.url.match(/^\/rules\/([^/?]+)/);
  if (req.method !== 'GET' || !match) {
    res.writeHead(404, { 'Content-Type': 'application/json' });
    res.end(JSON.stringify({ error: 'Not found', url: req.url }));
    return;
  }

  const id = match[1];
  const filePath = path.join(RULES_DIR, id + '.json');

  fs.readFile(filePath, 'utf8', (err, data) => {
    if (err) {
      console.error(`[stub-server] Rule file not found: ${filePath}`);
      res.writeHead(404, { 'Content-Type': 'application/json' });
      res.end(JSON.stringify({ error: `Rule set '${id}' not found` }));
      return;
    }
    console.log(`[stub-server] Serving rules for: ${id}`);
    res.writeHead(200, { 'Content-Type': 'application/json' });
    res.end(data);
  });
});

server.listen(PORT, () => {
  console.log(`[stub-server] Listening on http://localhost:${PORT}`);
  console.log(`[stub-server] Rules directory: ${RULES_DIR}`);
});
