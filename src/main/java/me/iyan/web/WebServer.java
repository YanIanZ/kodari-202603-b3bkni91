package me.iyan.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import lombok.Getter;
import me.iyan.Broker;
import me.iyan.data.PriceHistory;
import me.iyan.market.Asset;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Executors;

public class WebServer {

    private final Broker plugin;
    private HttpServer server;
    @Getter
    private boolean running;
    private String authToken;

    public WebServer(Broker plugin) {
        this.plugin = plugin;
    }

    public void start() {
        FileConfiguration cfg = plugin.getFileManager().getConfig("setting.yml");
        if (cfg == null || !cfg.getBoolean("web.enabled", false)) return;

        int port = cfg.getInt("web.port", 8080);
        authToken = cfg.getString("web.auth-token", "");

        try {
            server = HttpServer.create(new InetSocketAddress(port), 0);
            server.createContext("/", this::handleRoot);
            server.createContext("/api/assets", this::handleAssets);
            server.createContext("/api/chart/", this::handleChart);
            server.createContext("/api/status", this::handleStatus);
            server.setExecutor(Executors.newFixedThreadPool(4));
            server.start();
            running = true;
            plugin.getLogger().info("Web dashboard started on port " + port + " → http://localhost:" + port);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to start web server: " + e.getMessage());
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(1);
            server = null;
            running = false;
        }
    }

    private void handleRoot(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) { respond(ex, 405, "Method Not Allowed"); return; }
        String html = buildDashboardHtml();
        respondHtml(ex, 200, html);
    }

    private void handleAssets(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) { respond(ex, 405, "Method Not Allowed"); return; }
        if (!checkAuth(ex)) return;

        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Asset asset : plugin.getTradingManager().getAllAssets()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("{");
            sb.append("\"id\":\"").append(escape(asset.getId())).append("\",");
            sb.append("\"name\":\"").append(escape(stripColor(asset.getDisplayName()))).append("\",");
            sb.append("\"symbol\":\"").append(escape(asset.getSymbol())).append("\",");
            sb.append("\"price\":").append(String.format("%.4f", asset.getPrice())).append(",");
            sb.append("\"basePrice\":").append(String.format("%.4f", asset.getBasePrice())).append(",");
            sb.append("\"change\":").append(String.format("%.4f", asset.getPriceChange())).append(",");
            sb.append("\"buyVolume\":").append(String.format("%.2f", asset.getBuyVolume())).append(",");
            sb.append("\"sellVolume\":").append(String.format("%.2f", asset.getSellVolume())).append(",");
            sb.append("\"priceUp\":").append(asset.isPriceUp());
            sb.append("}");
        }
        sb.append("]");
        respondJson(ex, 200, sb.toString());
    }

    private void handleChart(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) { respond(ex, 405, "Method Not Allowed"); return; }
        if (!checkAuth(ex)) return;

        String path = ex.getRequestURI().getPath();
        String assetId = path.replace("/api/chart/", "").trim();
        if (assetId.isEmpty()) { respond(ex, 400, "Missing asset ID"); return; }

        Asset asset = plugin.getTradingManager().getAsset(assetId);
        if (asset == null) { respond(ex, 404, "Asset not found"); return; }

        String query = ex.getRequestURI().getQuery();
        int limit = 100;
        if (query != null && query.startsWith("limit=")) {
            try { limit = Integer.parseInt(query.substring(6)); } catch (NumberFormatException ignored) {}
        }
        limit = Math.min(limit, 500);

        List<PriceHistory> history = asset.getPriceHistory();
        int from = Math.max(0, history.size() - limit);
        StringBuilder sb = new StringBuilder("{\"asset\":\"");
        sb.append(escape(assetId)).append("\",\"data\":[");
        boolean first = true;
        for (int i = from; i < history.size(); i++) {
            PriceHistory ph = history.get(i);
            if (!first) sb.append(",");
            first = false;
            sb.append("{\"time\":").append(ph.getTimestamp()).append(",\"price\":").append(String.format("%.4f", ph.getPrice())).append("}");
        }
        sb.append("]}");
        respondJson(ex, 200, sb.toString());
    }

    private void handleStatus(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) { respond(ex, 405, "Method Not Allowed"); return; }
        if (!checkAuth(ex)) return;

        boolean open = plugin.getTradingManager().isMarketOpen();
        int players = plugin.getServer().getOnlinePlayers().size();
        String json = "{\"marketOpen\":" + open + ",\"onlinePlayers\":" + players
            + ",\"assetCount\":" + plugin.getTradingManager().getAllAssets().size() + "}";
        respondJson(ex, 200, json);
    }

    private boolean checkAuth(HttpExchange ex) throws IOException {
        if (authToken == null || authToken.isEmpty()) return true;
        String header = ex.getRequestHeaders().getFirst("Authorization");
        if (header == null || !header.equals("Bearer " + authToken)) {
            respond(ex, 401, "Unauthorized");
            return false;
        }
        return true;
    }

    private void respond(HttpExchange ex, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private void respondJson(HttpExchange ex, int code, String json) throws IOException {
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        respond(ex, code, json);
    }

    private void respondHtml(HttpExchange ex, int code, String html) throws IOException {
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        respond(ex, code, html);
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String stripColor(String s) {
        if (s == null) return "";
        return s.replaceAll("(?i)(&|§)[0-9a-fk-or]", "").replaceAll("&#[0-9a-fA-F]{6}", "");
    }

    private String buildDashboardHtml() {
        Collection<Asset> assets = plugin.getTradingManager().getAllAssets();
        StringBuilder assetButtons = new StringBuilder();
        for (Asset a : assets) {
            assetButtons.append("<button class='asset-btn' onclick=\"loadChart('")
                .append(escape(a.getId())).append("')\">")
                .append(escape(stripColor(a.getDisplayName()))).append(" (").append(escape(a.getSymbol())).append(")</button>\n");
        }

        return "<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<title>Broker Trading Dashboard</title>"
            + "<script src='https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js'></script>"
            + "<style>"
            + "* { margin:0; padding:0; box-sizing:border-box; }"
            + "body { background:#0d1117; color:#e6edf3; font-family:'Segoe UI',Arial,sans-serif; }"
            + ".header { background:#161b22; padding:16px 24px; border-bottom:1px solid #30363d; display:flex; align-items:center; gap:12px; }"
            + ".header h1 { font-size:1.4rem; color:#58a6ff; } .header .status { font-size:.85rem; padding:4px 10px; border-radius:12px; }"
            + ".open { background:#1a4a2e; color:#3fb950; } .closed { background:#4a1a1a; color:#f85149; }"
            + ".main { display:flex; height:calc(100vh - 57px); }"
            + ".sidebar { width:220px; background:#161b22; border-right:1px solid #30363d; padding:16px; overflow-y:auto; }"
            + ".sidebar h3 { color:#8b949e; font-size:.75rem; text-transform:uppercase; letter-spacing:.08em; margin-bottom:12px; }"
            + ".asset-btn { width:100%; text-align:left; background:#21262d; border:1px solid #30363d; color:#e6edf3; padding:10px 12px; border-radius:6px; cursor:pointer; margin-bottom:6px; font-size:.9rem; transition:background .15s; }"
            + ".asset-btn:hover,.asset-btn.active { background:#388bfd26; border-color:#388bfd; color:#58a6ff; }"
            + ".content { flex:1; display:flex; flex-direction:column; padding:20px; gap:16px; overflow:hidden; }"
            + ".stats-row { display:flex; gap:12px; flex-wrap:wrap; }"
            + ".stat-card { background:#161b22; border:1px solid #30363d; border-radius:8px; padding:14px 18px; min-width:140px; }"
            + ".stat-card .label { color:#8b949e; font-size:.75rem; margin-bottom:4px; }"
            + ".stat-card .value { font-size:1.3rem; font-weight:600; }"
            + ".up { color:#3fb950; } .down { color:#f85149; }"
            + ".chart-container { flex:1; background:#161b22; border:1px solid #30363d; border-radius:8px; padding:16px; position:relative; }"
            + ".chart-container h3 { color:#8b949e; font-size:.85rem; margin-bottom:12px; }"
            + "#chartCanvas { width:100% !important; }"
            + ".refresh-btn { background:#238636; border:none; color:#fff; padding:6px 16px; border-radius:6px; cursor:pointer; font-size:.85rem; }"
            + ".refresh-btn:hover { background:#2ea043; }"
            + ".footer { color:#8b949e; font-size:.75rem; text-align:center; padding:8px; }"
            + "</style></head><body>"
            + "<div class='header'><h1>📈 Broker Trading Dashboard</h1>"
            + "<span id='marketStatus' class='status'>Loading...</span>"
            + "<button class='refresh-btn' onclick='refresh()'>↻ Refresh</button></div>"
            + "<div class='main'><div class='sidebar'><h3>Assets</h3>"
            + assetButtons.toString()
            + "</div><div class='content'>"
            + "<div class='stats-row' id='statsRow'></div>"
            + "<div class='chart-container'><h3 id='chartTitle'>Select an asset to view chart</h3>"
            + "<canvas id='chartCanvas'></canvas></div>"
            + "</div></div>"
            + "<div class='footer'>Broker Trading Platform — Real-time data</div>"
            + "<script>"
            + "let chart=null,currentAsset=null,authToken='',refreshInterval=null;"
            + "function getHeaders(){return authToken?{'Authorization':'Bearer '+authToken}:{};}"
            + "async function refresh(){loadStatus();if(currentAsset)loadChart(currentAsset);}"
            + "async function loadStatus(){"
            + "const r=await fetch('/api/assets',{headers:getHeaders()});"
            + "if(!r.ok)return;"
            + "const data=await r.json();"
            + "const stats=document.getElementById('statsRow');stats.innerHTML='';"
            + "data.forEach(a=>{"
            + "const d=document.createElement('div');d.className='stat-card';"
            + "const cls=a.priceUp?'up':'down';"
            + "const arrow=a.priceUp?'↑':'↓';"
            + "d.innerHTML=`<div class='label'>${a.symbol}</div><div class='value ${cls}'>$${a.price.toFixed(4)}</div><div class='label'>${arrow} ${Math.abs(a.change).toFixed(2)}%</div>`;"
            + "stats.appendChild(d);});"
            + "const st=document.getElementById('marketStatus');"
            + "const sr=await fetch('/api/status',{headers:getHeaders()});"
            + "if(sr.ok){const s=await sr.json();st.textContent=s.marketOpen?'OPEN':'CLOSED';st.className='status '+(s.marketOpen?'open':'closed');}"
            + "}"
            + "async function loadChart(id){"
            + "currentAsset=id;"
            + "document.querySelectorAll('.asset-btn').forEach(b=>b.classList.remove('active'));"
            + "const btn=Array.from(document.querySelectorAll('.asset-btn')).find(b=>b.onclick.toString().includes(`'${id}'`));"
            + "if(btn)btn.classList.add('active');"
            + "const r=await fetch('/api/chart/'+id+'?limit=200',{headers:getHeaders()});"
            + "if(!r.ok)return;"
            + "const json=await r.json();"
            + "const labels=json.data.map(d=>new Date(d.time).toLocaleTimeString());"
            + "const prices=json.data.map(d=>d.price);"
            + "document.getElementById('chartTitle').textContent=id.toUpperCase()+' Price Chart';"
            + "const ctx=document.getElementById('chartCanvas').getContext('2d');"
            + "if(chart)chart.destroy();"
            + "const gradient=ctx.createLinearGradient(0,0,0,400);"
            + "gradient.addColorStop(0,'rgba(88,166,255,0.3)');"
            + "gradient.addColorStop(1,'rgba(88,166,255,0.0)');"
            + "chart=new Chart(ctx,{type:'line',data:{labels:labels,datasets:[{label:id.toUpperCase(),data:prices,"
            + "borderColor:'#58a6ff',backgroundColor:gradient,borderWidth:2,pointRadius:0,fill:true,tension:0.3}]},"
            + "options:{responsive:true,animation:{duration:300},plugins:{legend:{display:false},"
            + "tooltip:{mode:'index',intersect:false,backgroundColor:'#1c2128',borderColor:'#30363d',borderWidth:1,titleColor:'#e6edf3',bodyColor:'#8b949e'}},"
            + "scales:{x:{display:true,ticks:{color:'#8b949e',maxTicksLimit:8},grid:{color:'#21262d'}},"
            + "y:{display:true,ticks:{color:'#8b949e',callback:v=>'$'+v.toFixed(2)},grid:{color:'#21262d'}}}}});"
            + "}"
            + "loadStatus();"
            + "refreshInterval=setInterval(refresh,5000);"
            + "</script></body></html>";
    }
}