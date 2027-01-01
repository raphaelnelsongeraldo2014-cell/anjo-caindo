package com.anjocaido.mobile;

import android.app.Activity;
import android.app.AlertDialog;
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

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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

        TextView eyebrow = text("PAINEL PESSOAL · FERRAMENTAS SEGURAS", 11, MUTED, true);
        eyebrow.setLetterSpacing(0.08f);
        page.addView(eyebrow);

        FrameLayout avatarFrame = new FrameLayout(this);
        avatarFrame.setBackground(oval(ACCENT));
        avatarFrame.setPadding(dp(3), dp(3), dp(3), dp(3));
        LinearLayout.LayoutParams avatarFrameParams = new LinearLayout.LayoutParams(dp(88), dp(88));
        avatarFrameParams.gravity = Gravity.CENTER_HORIZONTAL;
        avatarFrameParams.topMargin = dp(18);
        avatarFrameParams.bottomMargin = dp(10);
        page.addView(avatarFrame, avatarFrameParams);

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

        TextView title = text("ANJO\nCAIDO", 40, ACCENT, true);
        title.setTypeface(Typeface.create("monospace", Typeface.BOLD));
        title.setShadowLayer(dp(2), dp(3), dp(3), Color.rgb(112, 0, 100));
        title.setLetterSpacing(0.04f);
        title.setLineSpacing(-dp(5), 1f);
        title.setPadding(0, dp(4), 0, dp(2));
        page.addView(title);

        TextView subtitle = text("FERRAMENTAS DE REDE  •  VERSAO 1.0", 11, MUTED, true);
        subtitle.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        subtitle.setPadding(0, 0, 0, dp(22));
        page.addView(subtitle);

        View divider = new View(this);
        divider.setBackgroundColor(CYAN);
        page.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        TextView menuHeading = text("ESCOLHA UMA FUNCAO", 12, CYAN, true);
        menuHeading.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        menuHeading.setPadding(0, dp(22), 0, dp(10));
        page.addView(menuHeading);

        String[] labels = {
                "Consultar informacoes de um IP publico",
                "Ver informacoes da rede local",
                "Testar conexao com a internet",
                "Consultar DNS de example.com",
                "Ver status do Firewall do Windows",
                "Consultar clima de uma cidade",
                "Ver dados deste dispositivo",
                "Validar digitos de um CPF localmente"
        };
        menuButtons = new Button[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int option = i + 1;
            Button button = new Button(this);
            button.setAllCaps(false);
            button.setText("[" + option + "] " + labels[i]);
            button.setTextColor(i == 0 ? CYAN : TEXT);
            button.setTextSize(13);
            button.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            button.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
            button.setPadding(dp(8), 0, dp(8), 0);
            button.setBackgroundColor(Color.TRANSPARENT);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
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

        TextView prompt = text("ANJO CAIDO >", 13, CYAN, true);
        prompt.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        prompt.setPadding(0, dp(12), 0, 0);
        page.addView(prompt);

        TextView privacy = text(
                "CPF validado localmente. Consultas de IP e clima usam APIs publicas.",
                10, MUTED, false);
        privacy.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
        privacy.setPadding(dp(2), dp(16), dp(2), 0);
        page.addView(privacy);
        return scroll;
    }

    private void handleOption(int option) {
        switch (option) {
            case 1:
                ask("Consultar IP publico", "Digite um IPv4 publico", InputType.TYPE_CLASS_TEXT,
                        value -> runTask(() -> lookupIp(value)));
                break;
            case 2:
                showResult("REDE LOCAL\n\n" + localNetworkInfo());
                break;
            case 3:
                runTask(this::testConnection);
                break;
            case 4:
                runTask(this::lookupDns);
                break;
            case 5:
                showResult("FIREWALL\n\nA consulta do status do Firewall do Windows existe na versao para PC. " +
                        "No Android, o sistema gerencia essa protecao automaticamente.");
                break;
            case 6:
                ask("Consultar clima", "Digite o nome da cidade", InputType.TYPE_CLASS_TEXT,
                        value -> runTask(() -> lookupWeather(value)));
                break;
            case 7:
                showResult("ESTE DISPOSITIVO\n\nModelo: " + Build.MANUFACTURER + " " + Build.MODEL
                        + "\nAndroid: " + Build.VERSION.RELEASE
                        + "\nVersao do sistema: API " + Build.VERSION.SDK_INT);
                break;
            case 8:
                ask("Validar CPF localmente", "Digite o CPF (nao sera enviado nem salvo)",
                        InputType.TYPE_CLASS_NUMBER,
                        value -> showResult(validateCpf(value)
                                ? "CPF\n\nOs digitos verificadores sao validos.\nIsso nao confirma titularidade ou cadastro."
                                : "CPF\n\nFormato ou digitos verificadores invalidos.\nO numero foi verificado localmente e nao foi enviado nem salvo."));
                break;
            default:
                showResult("Opcao nao disponivel.");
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
            });
        });
    }

    private interface BackgroundAction {
        String run() throws Exception;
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
