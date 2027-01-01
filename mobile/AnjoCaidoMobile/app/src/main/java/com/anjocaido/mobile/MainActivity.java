package com.anjocaido.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import javax.net.ssl.HttpsURLConnection;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final int BACKGROUND = Color.rgb(13, 13, 16);
    private static final int SURFACE = Color.rgb(27, 27, 32);
    private static final int ACCENT = Color.rgb(238, 0, 214);
    private static final int CYAN = Color.rgb(76, 222, 222);
    private static final int TEXT = Color.rgb(244, 242, 244);
    private static final int MUTED = Color.rgb(164, 160, 166);

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private TextView resultView;
    private Button[] menuButtons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        setContentView(buildScreen());
    }

    private View buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BACKGROUND);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(28), dp(20), dp(28));
        scroll.addView(page);

        LinearLayout brandRow = new LinearLayout(this);
        brandRow.setGravity(Gravity.CENTER_VERTICAL);
        page.addView(brandRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = text(renderAsciiLogo(), 8, ACCENT, true);
        title.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        title.setShadowLayer(dp(1), dp(1), dp(1), Color.rgb(112, 0, 100));
        title.setIncludeFontPadding(false);
        title.setLineSpacing(0, 1f);
        brandRow.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout avatarFrame = new FrameLayout(this);
        avatarFrame.setBackground(oval(ACCENT));
        avatarFrame.setPadding(dp(2), dp(2), dp(2), dp(2));
        LinearLayout.LayoutParams avatarFrameParams = new LinearLayout.LayoutParams(dp(48), dp(48));
        avatarFrameParams.leftMargin = dp(6);
        brandRow.addView(avatarFrame, avatarFrameParams);

        ImageView avatar = new ImageView(this);
        avatar.setImageResource(R.drawable.profile_photo);
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        avatar.setClipToOutline(true);
        avatar.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        avatarFrame.addView(avatar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView subtitle = text("FERRAMENTAS DE DIAGNOSTICO  •  VERSAO 1.0", 10, MUTED, true);
        subtitle.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        subtitle.setPadding(0, dp(12), 0, dp(14));
        page.addView(subtitle);

        View divider = new View(this);
        divider.setBackgroundColor(CYAN);
        page.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        TextView menuHeading = text("MENU PRINCIPAL", 11, CYAN, true);
        menuHeading.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        menuHeading.setPadding(0, dp(12), 0, dp(8));
        page.addView(menuHeading);

        String[] labels = {
                "Diagnostico Web",
                "IP Publico",
                "Teste TCP",
                "SSL/TLS",
                "Auditoria HTTP",
                "Logs",
                "Exportar Logs",
                "Sistema",
                "Sair"
        };
        menuButtons = new Button[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int option = i == labels.length - 1 ? 0 : i + 1;
            Button button = new Button(this);
            button.setAllCaps(false);
            String numberLabel = option == 0 ? "0" : Integer.toString(option);
            button.setText("[" + numberLabel + "] " + labels[i]);
            button.setTextColor(option == 0 ? ACCENT : TEXT);
            button.setTextSize(14);
            button.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            button.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
            button.setPadding(0, 0, dp(4), 0);
            button.setBackgroundColor(Color.TRANSPARENT);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(34));
            page.addView(button, params);
            menuButtons[i] = button;
            button.setOnClickListener(v -> handleOption(option));
        }

        resultView = text("Escolha uma funcao para ver os resultados aqui.", 14, MUTED, false);
        resultView.setGravity(Gravity.TOP | Gravity.LEFT);
        resultView.setPadding(dp(15), dp(15), dp(15), dp(15));
        resultView.setMinHeight(dp(110));
        resultView.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
        resultView.setBackground(rounded(Color.rgb(11, 11, 13), dp(3), CYAN));
        LinearLayout.LayoutParams resultParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        resultParams.topMargin = dp(12);
        page.addView(resultView, resultParams);

        TextView prompt = text("ANJO CAIDO >", 12, ACCENT, true);
        prompt.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        prompt.setPadding(0, dp(12), 0, 0);
        page.addView(prompt);

        TextView privacy = text(
                "Diagnosticos passivos para sites publicos autorizados. Logs locais nao guardam IPs ou URLs.",
                10, MUTED, false);
        privacy.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
        privacy.setPadding(dp(2), dp(16), dp(2), 0);
        page.addView(privacy);
        return scroll;
    }

    private void handleOption(int option) {
        switch (option) {
            case 1:
                ask("Diagnostico web", "URL HTTPS do seu site autorizado",
                        InputType.TYPE_CLASS_TEXT,
                        value -> runTask("Diagnostico web", () -> diagnoseWeb(value)));
                break;
            case 2:
                ask("Consultar IP publico", "Digite um IPv4 publico",
                        InputType.TYPE_CLASS_TEXT,
                        value -> runTask("Consultar IP publico", () -> lookupIp(value)));
                break;
            case 3:
                ask("Teste TCP", "Host publico do seu site autorizado",
                        InputType.TYPE_CLASS_TEXT,
                        host -> ask("Teste TCP", "Porta web: 80 ou 443",
                                InputType.TYPE_CLASS_NUMBER,
                                port -> runTask("Teste TCP", () -> testTcp(host, port))));
                break;
            case 4:
                ask("Verificar SSL/TLS", "URL HTTPS do seu site autorizado",
                        InputType.TYPE_CLASS_TEXT,
                        value -> runTask("Verificar SSL/TLS", () -> inspectTls(value)));
                break;
            case 5:
                ask("Auditoria HTTP", "URL HTTPS do seu site autorizado",
                        InputType.TYPE_CLASS_TEXT,
                        value -> runTask("Auditoria HTTP", () -> auditHttpHeaders(value)));
                break;
            case 6:
                showResult(readLogs());
                recordAction("Ver logs locais");
                break;
            case 7:
                recordAction("Exportar logs");
                requestLogExport();
                break;
            case 8:
                showResult("ESTE DISPOSITIVO\n\nModelo: " + Build.MANUFACTURER + " " + Build.MODEL
                        + "\nAndroid: " + Build.VERSION.RELEASE
                        + "\nVersao do sistema: API " + Build.VERSION.SDK_INT);
                recordAction("Informacoes do sistema");
                break;
            case 0:
                finish();
                break;
            default:
                showResult("Opcao nao disponivel.");
        }
    }

    private String renderAsciiLogo() {
        StringBuilder logo = new StringBuilder();
        for (int row = 0; row < 5; row++) {
            for (char letter : "ANJO".toCharArray()) {
                logo.append(glyph(letter)[row]).append(' ');
            }
            logo.append("  ");
            for (char letter : "CAIDO".toCharArray()) {
                logo.append(glyph(letter)[row]).append(' ');
            }
            if (row < 4) logo.append('\n');
        }
        return logo.toString();
    }

    private String[] glyph(char letter) {
        switch (letter) {
            case 'A': return new String[]{" ### ", "#   #", "#####", "#   #", "#   #"};
            case 'N': return new String[]{"#   #", "##  #", "# # #", "#  ##", "#   #"};
            case 'J': return new String[]{"  ###", "    #", "    #", "#   #", " ### "};
            case 'O': return new String[]{" ### ", "#   #", "#   #", "#   #", " ### "};
            case 'C': return new String[]{" ### ", "#   #", "#    ", "#   #", " ### "};
            case 'I': return new String[]{"#####", "  #  ", "  #  ", "  #  ", "#####"};
            case 'D': return new String[]{"#### ", "#   #", "#   #", "#   #", "#### "};
            default: return new String[]{"     ", "     ", "     ", "     ", "     "};
        }
    }

    private interface InputAction {
        void run(String value);
    }

    private void ask(String title, String hint, int inputType, InputAction action) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(inputType);
        input.setHint(hint);
        input.setHintTextColor(MUTED);
        input.setTextColor(TEXT);
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(input)
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Consultar", (dialog, which) -> {
                    String value = input.getText().toString().trim();
                    if (value.isEmpty()) {
                        showResult("Digite um valor antes de consultar.");
                    } else {
                        action.run(value);
                    }
                })
                .show();
    }

    private void runTask(BackgroundAction action) {
        runTask(null, action);
    }

    private void runTask(String logLabel, BackgroundAction action) {
        showResult("Consultando... aguarde.");
        setButtonsEnabled(false);
        worker.execute(() -> {
            String result;
            try {
                result = action.run();
            } catch (Exception error) {
                result = "A consulta falhou: " + safeMessage(error);
            }
            String finalResult = result;
            mainHandler.post(() -> {
                setButtonsEnabled(true);
                showResult(finalResult);
                if (logLabel != null) recordAction(logLabel);
            });
        });
    }

    private interface BackgroundAction {
        String run() throws Exception;
    }

    private String diagnoseWeb(String rawUrl) throws Exception {
        URL url = requirePublicHttps(rawUrl);
        long started = System.nanoTime();
        HttpsURLConnection connection = openHttpsHead(url);
        try {
            int status = connection.getResponseCode();
            long elapsedMs = (System.nanoTime() - started) / 1_000_000;
            String result = "DIAGNOSTICO WEB\n\nHost: " + url.getHost()
                    + "\nResposta HTTPS: " + status
                    + "\nTempo: " + elapsedMs + " ms";
            if (status >= 300 && status < 400) {
                result += "\nRedirecionamento detectado; nao foi seguido.";
            }
            return result;
        } finally {
            connection.disconnect();
        }
    }

    private String testTcp(String rawHost, String rawPort) throws Exception {
        if (!"80".equals(rawPort) && !"443".equals(rawPort)) {
            return "Por seguranca, o teste TCP permite apenas as portas web 80 e 443.";
        }
        InetAddress[] addresses = resolvePublicHost(rawHost.trim());
        long started = System.nanoTime();
        try (Socket socket = new Socket()) {
            socket.connect(new java.net.InetSocketAddress(addresses[0], Integer.parseInt(rawPort)), 4000);
        }
        long elapsedMs = (System.nanoTime() - started) / 1_000_000;
        return "TESTE TCP\n\nConexao com " + rawHost.trim() + ":" + rawPort
                + " concluida em " + elapsedMs + " ms.";
    }

    private String inspectTls(String rawUrl) throws Exception {
        URL url = requirePublicHttps(rawUrl);
        HttpsURLConnection connection = openHttpsHead(url);
        try {
            int status = connection.getResponseCode();
            String cipher = connection.getCipherSuite();
            Certificate[] certificates = connection.getServerCertificates();
            if (certificates.length == 0 || !(certificates[0] instanceof X509Certificate)) {
                return "A conexao nao apresentou um certificado X.509 valido.";
            }

            X509Certificate certificate = (X509Certificate) certificates[0];
            long remainingMs = certificate.getNotAfter().getTime() - System.currentTimeMillis();
            long remainingDays = remainingMs / (24L * 60L * 60L * 1000L);
            SimpleDateFormat expiryFormat = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm 'UTC'", Locale.ROOT);
            expiryFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            return "SSL/TLS\n\nHTTPS validado para: " + url.getHost()
                    + "\nStatus HTTP: " + status
                    + "\nCifra: " + cipher
                    + "\nCertificado expira: " + expiryFormat.format(certificate.getNotAfter())
                    + "\nDias restantes: " + remainingDays;
        } finally {
            connection.disconnect();
        }
    }

    private String auditHttpHeaders(String rawUrl) throws Exception {
        URL url = requirePublicHttps(rawUrl);
        HttpsURLConnection connection = openHttpsHead(url);
        try {
            int status = connection.getResponseCode();
            String[] headers = {
                    "Strict-Transport-Security",
                    "Content-Security-Policy",
                    "X-Content-Type-Options",
                    "X-Frame-Options",
                    "Referrer-Policy"
            };
            StringBuilder result = new StringBuilder("AUDITORIA PASSIVA HTTP\n\nHost: ")
                    .append(url.getHost()).append("\nResposta: ").append(status);
            for (String header : headers) {
                result.append("\n[")
                        .append(connection.getHeaderField(header) == null ? "--" : "OK")
                        .append("] ").append(header);
            }
            result.append("\n\nFoi enviada apenas uma requisicao HEAD.");
            return result.toString();
        } finally {
            connection.disconnect();
        }
    }

    private URL requirePublicHttps(String rawUrl) throws Exception {
        URL url = new URL(rawUrl.trim());
        if (!"https".equalsIgnoreCase(url.getProtocol())
                || url.getHost().isEmpty()
                || url.getUserInfo() != null
                || (url.getPort() != -1 && url.getPort() != 443)) {
            throw new IllegalArgumentException(
                    "Informe uma URL HTTPS valida, sem credenciais, na porta padrao 443.");
        }
        resolvePublicHost(url.getHost());
        return url;
    }

    private InetAddress[] resolvePublicHost(String host) throws Exception {
        if (host.isEmpty() || "localhost".equalsIgnoreCase(host)
                || host.toLowerCase(Locale.ROOT).endsWith(".localhost")
                || host.toLowerCase(Locale.ROOT).endsWith(".local")) {
            throw new IllegalArgumentException("Use somente um host publico autorizado.");
        }
        InetAddress[] addresses = InetAddress.getAllByName(host);
        if (addresses.length == 0) throw new IOException("O host nao resolveu para um IP.");
        for (InetAddress address : addresses) {
            if (!isPublicAddress(address)) {
                throw new IllegalArgumentException(
                        "O host precisa resolver somente para enderecos IP publicos.");
            }
        }
        return addresses;
    }

    private boolean isPublicAddress(InetAddress address) {
        if (address.isAnyLocalAddress() || address.isLoopbackAddress()
                || address.isLinkLocalAddress() || address.isSiteLocalAddress()
                || address.isMulticastAddress()) {
            return false;
        }
        byte[] bytes = address.getAddress();
        if (address instanceof Inet4Address) {
            int first = bytes[0] & 0xff;
            int second = bytes[1] & 0xff;
            int third = bytes[2] & 0xff;
            return first != 0 && first != 10 && first != 127 && first < 224
                    && !(first == 100 && second >= 64 && second <= 127)
                    && !(first == 169 && second == 254)
                    && !(first == 172 && second >= 16 && second <= 31)
                    && !(first == 192 && (second == 0 || second == 2 || second == 168))
                    && !(first == 192 && second == 88 && third == 99)
                    && !(first == 198 && (second == 18 || second == 19 || second == 51))
                    && !(first == 203 && second == 0 && third == 113);
        }
        if (address instanceof Inet6Address) {
            return (bytes[0] & 0xe0) == 0x20
                    && !(bytes[0] == 0x20 && bytes[1] == 0x01
                    && (bytes[2] & 0xff) == 0x0d && (bytes[3] & 0xff) == 0xb8);
        }
        return false;
    }

    private HttpsURLConnection openHttpsHead(URL url) throws IOException {
        HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
        connection.setRequestMethod("HEAD");
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(8000);
        connection.setRequestProperty("User-Agent", "AnjoCaidoMobile/1.0");
        return connection;
    }

    private void recordAction(String label) {
        String timestamp = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        try (OutputStream output = openFileOutput("panel.log", MODE_APPEND)) {
            output.write((timestamp + " | " + label + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException error) {
            resultView.append("\n\nNao foi possivel gravar logs locais: " + safeMessage(error));
        }
    }

    private String readLogs() {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(openFileInput("panel.log"), StandardCharsets.UTF_8))) {
            StringBuilder result = new StringBuilder("LOGS LOCAIS\n\n");
            String line;
            while ((line = reader.readLine()) != null) result.append(line).append('\n');
            return result.toString();
        } catch (java.io.FileNotFoundException error) {
            return "LOGS LOCAIS\n\nNenhuma atividade registrada ainda.";
        } catch (IOException error) {
            return "Nao foi possivel ler os logs: " + safeMessage(error);
        }
    }

    private void requestLogExport() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TITLE, "anjo_caido_logs.txt");
        startActivityForResult(intent, 204);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != 204 || resultCode != RESULT_OK || data == null) return;
        Uri destination = data.getData();
        if (destination == null) {
            showResult("Nenhum arquivo foi selecionado para exportacao.");
            return;
        }
        try (OutputStream output = getContentResolver().openOutputStream(destination)) {
            if (output == null) throw new IOException("Nao foi possivel abrir o arquivo escolhido.");
            output.write(readLogs().getBytes(StandardCharsets.UTF_8));
            showResult("Logs exportados para o arquivo escolhido.\n"
                    + "O arquivo contem somente datas e nomes das funcoes, sem IPs ou URLs.");
        } catch (IOException error) {
            showResult("Falha ao exportar logs: " + safeMessage(error));
        }
    }

    private String lookupIp(String rawIp) throws Exception {
        String ip = normalizePublicIpv4(rawIp);
        if (ip == null) return "Endereco invalido. Digite um IPv4 publico global.";

        String fields = "success,message,ip,type,continent,country,region,connection";
        String url = "https://ipwho.is/" + URLEncoder.encode(ip, "UTF-8")
                + "?fields=" + URLEncoder.encode(fields, "UTF-8");
        JSONObject data = new JSONObject(httpGet(url));
        if (!data.optBoolean("success")) {
            return "A consulta nao retornou dados: " + data.optString("message", "motivo nao informado");
        }
        JSONObject connection = data.optJSONObject("connection");
        if (connection == null) connection = new JSONObject();
        return "IP PUBLICO\n\nIP: " + data.optString("ip", ip)
                + "\nPais: " + data.optString("country", "indisponivel")
                + "\nRegiao: " + data.optString("region", "indisponivel")
                + "\nContinente: " + data.optString("continent", "indisponivel")
                + "\nProvedor: " + connection.optString("isp", "indisponivel")
                + "\nOrganizacao: " + connection.optString("org", "indisponivel")
                + "\nASN: " + connection.optString("asn", "indisponivel")
                + "\n\nEstimativas publicas da rede; nao identificam uma pessoa.";
    }

    private String normalizePublicIpv4(String value) {
        String[] parts = value.trim().split("\\.", -1);
        if (parts.length != 4) return null;
        int[] octets = new int[4];
        try {
            for (int i = 0; i < parts.length; i++) {
                if (!parts[i].matches("[0-9]{1,3}")) return null;
                octets[i] = Integer.parseInt(parts[i]);
                if (octets[i] > 255) return null;
            }
        } catch (NumberFormatException error) {
            return null;
        }

        int first = octets[0];
        int second = octets[1];
        boolean nonPublic = first == 0 || first == 10 || first == 127
                || first >= 224
                || (first == 100 && second >= 64 && second <= 127)
                || (first == 169 && second == 254)
                || (first == 172 && second >= 16 && second <= 31)
                || (first == 192 && (second == 0 || second == 2 || second == 168))
                || (first == 192 && second == 88 && octets[2] == 99)
                || (first == 198 && (second == 18 || second == 19 || second == 51))
                || (first == 203 && second == 0 && octets[2] == 113);
        if (nonPublic) return null;

        return octets[0] + "." + octets[1] + "." + octets[2] + "." + octets[3];
    }

    private String localNetworkInfo() {
        StringBuilder output = new StringBuilder("Enderecos locais encontrados:\n");
        try {
            java.util.Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            if (interfaces == null) return output.append("\nNenhum endereco encontrado.").toString();
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();
                java.util.Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();
                    if (!address.isLoopbackAddress() && !address.isLinkLocalAddress()) {
                        output.append("\n").append(address.getHostAddress());
                    }
                }
            }
        } catch (Exception error) {
            output.append("\nNao foi possivel consultar: ").append(safeMessage(error));
        }
        return output.toString();
    }

    private String testConnection() throws Exception {
        try (Socket socket = new Socket()) {
            socket.connect(new java.net.InetSocketAddress("1.1.1.1", 53), 4000);
            return "TESTE DE CONEXAO\n\nConexao TCP com 1.1.1.1:53 concluida.";
        } catch (Exception error) {
            return "TESTE DE CONEXAO\n\nNao foi possivel conectar a 1.1.1.1:53.\n"
                    + "O acesso pode estar bloqueado ou sem internet.";
        }
    }

    private String lookupDns() throws Exception {
        InetAddress[] addresses = InetAddress.getAllByName("example.com");
        StringBuilder output = new StringBuilder("DNS DE EXAMPLE.COM\n");
        for (InetAddress address : addresses) {
            output.append("\n").append(address.getHostAddress());
        }
        return output.toString();
    }

    private String lookupWeather(String city) throws Exception {
        String geocodeUrl = "https://geocoding-api.open-meteo.com/v1/search?name="
                + URLEncoder.encode(city, "UTF-8") + "&count=1&language=pt&format=json";
        JSONObject geocode = new JSONObject(httpGet(geocodeUrl));
        org.json.JSONArray results = geocode.optJSONArray("results");
        if (results == null || results.length() == 0) {
            return "Nao encontrei a cidade: " + city;
        }
        JSONObject location = results.getJSONObject(0);
        String forecastUrl = "https://api.open-meteo.com/v1/forecast?latitude="
                + location.getDouble("latitude") + "&longitude=" + location.getDouble("longitude")
                + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m"
                + "&timezone=auto";
        JSONObject current = new JSONObject(httpGet(forecastUrl)).getJSONObject("current");
        return "CLIMA\n\nLocal: " + location.optString("name")
                + ", " + location.optString("country")
                + "\nTemperatura: " + current.optDouble("temperature_2m") + " C"
                + "\nSensacao termica: " + current.optDouble("apparent_temperature") + " C"
                + "\nUmidade: " + current.optInt("relative_humidity_2m") + "%"
                + "\nVento: " + current.optDouble("wind_speed_10m") + " km/h"
                + "\nPrecipitacao: " + current.optDouble("precipitation") + " mm";
    }

    private String httpGet(String urlString) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(urlString).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(10000);
        connection.setRequestProperty("User-Agent", "AnjoCaidoMobile/1.0");
        try {
            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            if (stream == null) throw new java.io.IOException("Resposta HTTP " + status);
            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) body.append(line);
            }
            if (status < 200 || status >= 300) {
                throw new java.io.IOException("Resposta HTTP " + status);
            }
            return body.toString();
        } finally {
            connection.disconnect();
        }
    }

    private boolean validateCpf(String value) {
        String digits = value.replaceAll("[.\\-\\s]", "");
        if (!digits.matches("[0-9]{11}") || digits.matches("(\\d)\\1{10}")) return false;
        int[] numbers = new int[11];
        for (int i = 0; i < digits.length(); i++) numbers[i] = digits.charAt(i) - '0';
        for (int length = 9; length <= 10; length++) {
            int sum = 0;
            for (int i = 0; i < length; i++) sum += numbers[i] * (length + 1 - i);
            int remainder = (sum * 10) % 11;
            if (remainder == 10) remainder = 0;
            if (numbers[length] != remainder) return false;
        }
        return true;
    }

    private void showResult(String message) {
        resultView.setText(message);
        resultView.setTextColor(TEXT);
    }

    private void setButtonsEnabled(boolean enabled) {
        if (menuButtons == null) return;
        for (Button button : menuButtons) button.setEnabled(enabled);
    }

    private String safeMessage(Exception error) {
        String message = error.getMessage();
        return message == null || message.isEmpty() ? error.getClass().getSimpleName() : message;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable rounded(int color, int radius, int strokeColor) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(radius);
        background.setStroke(dp(1), strokeColor);
        return background;
    }

    private GradientDrawable oval(int color) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setShape(GradientDrawable.OVAL);
        return background;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}
