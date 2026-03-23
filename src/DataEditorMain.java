import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.table.DefaultTableModel;

public class DataEditorMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                    | UnsupportedLookAndFeelException ignored) {
            }

            Path pastaInicial = args.length > 0 ? Paths.get(args[0]) : Paths.get("data");
            EditorFrame frame = new EditorFrame(pastaInicial);
            frame.setVisible(true);
        });
    }

    private static class EditorFrame extends JFrame {
        private final JTextField pathField;
        private final Dataset dataset;

        private final DefaultTableModel professoresModel;
        private final DefaultTableModel cursosModel;
        private final DefaultTableModel disciplinasModel;

        private final JComboBox<String> professorCombo;
        private final JButton[][] matrizBotoes;

        EditorFrame(Path pastaInicial) {
            super("Editor de Dataset - Grade Escolar");
            this.dataset = new Dataset();
            this.pathField = new JTextField(pastaInicial.toString(), 42);

            this.professoresModel = new DefaultTableModel(new Object[] { "id", "nome" }, 0);
            this.cursosModel = new DefaultTableModel(new Object[] { "id", "nome", "turno" }, 0);
            this.disciplinasModel = new DefaultTableModel(
                    new Object[] { "id", "nome", "aulasPorSemana", "periodo", "professorId", "cursoId" },
                    0);

            this.professorCombo = new JComboBox<>();
            this.matrizBotoes = new JButton[5][16];

            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setMinimumSize(new Dimension(1300, 760));
            setLocationRelativeTo(null);
            setLayout(new BorderLayout(10, 10));

            add(criarPainelTopo(), BorderLayout.NORTH);
            add(criarAbas(), BorderLayout.CENTER);

            carregarDataset();
        }

        private JPanel criarPainelTopo() {
            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
            top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

            JButton escolherPastaBtn = new JButton("Escolher pasta");
            escolherPastaBtn.addActionListener(e -> escolherPasta());

            JButton carregarBtn = new JButton("Carregar");
            carregarBtn.addActionListener(e -> carregarDataset());

            JButton salvarBtn = new JButton("Salvar");
            salvarBtn.addActionListener(e -> salvarDataset());

            top.add(new JLabel("Pasta de dados:"));
            top.add(pathField);
            top.add(escolherPastaBtn);
            top.add(carregarBtn);
            top.add(salvarBtn);

            return top;
        }

        private JTabbedPane criarAbas() {
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Professores", criarAbaProfessores());
            tabs.addTab("Cursos", criarAbaCursos());
            tabs.addTab("Disciplinas", criarAbaDisciplinas());
            tabs.addTab("Preferencias", criarAbaPreferencias());
            return tabs;
        }

        private JPanel criarAbaProfessores() {
            JTable table = new JTable(professoresModel);
            table.setRowHeight(24);
            JScrollPane scroll = new JScrollPane(table);

            JButton add = new JButton("Adicionar");
            add.addActionListener(e -> professoresModel.addRow(new Object[] { "", "" }));
            JButton del = new JButton("Remover selecionado");
            del.addActionListener(e -> removerSelecionado(table, professoresModel));

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
            actions.add(add);
            actions.add(del);

            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            panel.add(actions, BorderLayout.NORTH);
            panel.add(scroll, BorderLayout.CENTER);
            return panel;
        }

        private JPanel criarAbaCursos() {
            JTable table = new JTable(cursosModel);
            table.setRowHeight(24);
            JComboBox<String> turnoEditor = new JComboBox<>(new String[] { "MATUTINO", "DIURNO", "NOTURNO", "INTEGRAL" });
            table.getColumnModel().getColumn(2).setCellEditor(new javax.swing.DefaultCellEditor(turnoEditor));

            JScrollPane scroll = new JScrollPane(table);

            JButton add = new JButton("Adicionar");
            add.addActionListener(e -> cursosModel.addRow(new Object[] { "", "", "MATUTINO" }));
            JButton del = new JButton("Remover selecionado");
            del.addActionListener(e -> removerSelecionado(table, cursosModel));

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
            actions.add(add);
            actions.add(del);

            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            panel.add(actions, BorderLayout.NORTH);
            panel.add(scroll, BorderLayout.CENTER);
            return panel;
        }

        private JPanel criarAbaDisciplinas() {
            JTable table = new JTable(disciplinasModel);
            table.setRowHeight(24);
            JScrollPane scroll = new JScrollPane(table);

            JButton add = new JButton("Adicionar");
            add.addActionListener(e -> disciplinasModel.addRow(new Object[] { "", "", "2", "1", "", "" }));
            JButton del = new JButton("Remover selecionado");
            del.addActionListener(e -> removerSelecionado(table, disciplinasModel));

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
            actions.add(add);
            actions.add(del);

            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            panel.add(actions, BorderLayout.NORTH);
            panel.add(scroll, BorderLayout.CENTER);
            return panel;
        }

        private JPanel criarAbaPreferencias() {
            JPanel panel = new JPanel(new BorderLayout(8, 8));
            panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
            professorCombo.setPreferredSize(new Dimension(280, 28));
            professorCombo.addActionListener(e -> renderizarMatrizProfessorSelecionado());

            JButton resetBtn = new JButton("Resetar professor para 1");
            resetBtn.addActionListener(e -> resetarProfessorSelecionado());

            JLabel legenda = new JLabel("Clique para alternar: 0=Proibido | 1=Neutro | 2=Preferido");
            legenda.setFont(legenda.getFont().deriveFont(Font.BOLD));

            top.add(new JLabel("Professor:"));
            top.add(professorCombo);
            top.add(resetBtn);
            top.add(legenda);

            JPanel matriz = new JPanel(new GridBagLayout());
            matriz.setBorder(BorderFactory.createTitledBorder("Matriz de preferencias (5 x 16)"));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(2, 2, 2, 2);

            gbc.gridx = 0;
            gbc.gridy = 0;
            matriz.add(new JLabel("Dia/H"), gbc);

            for (int h = 0; h < 16; h++) {
                gbc.gridx = h + 1;
                matriz.add(new JLabel(String.valueOf(h)), gbc);
            }

            for (int d = 0; d < 5; d++) {
                gbc.gridy = d + 1;
                gbc.gridx = 0;
                matriz.add(new JLabel("Dia " + d), gbc);
                for (int h = 0; h < 16; h++) {
                    gbc.gridx = h + 1;
                    JButton b = new JButton("1");
                    b.setPreferredSize(new Dimension(44, 32));
                    b.setAction(new AlternarPreferenciaAction(d, h));
                    b.setText("1");
                    aplicarEstiloBotaoPreferencia(b, 1);
                    matrizBotoes[d][h] = b;
                    matriz.add(b, gbc);
                }
            }

            panel.add(top, BorderLayout.NORTH);
            panel.add(new JScrollPane(matriz), BorderLayout.CENTER);
            return panel;
        }

        private void removerSelecionado(JTable table, DefaultTableModel model) {
            int row = table.getSelectedRow();
            if (row >= 0) {
                model.removeRow(row);
            }
        }

        private void escolherPasta() {
            JFileChooser chooser = new JFileChooser(pathField.getText());
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            int result = chooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                pathField.setText(chooser.getSelectedFile().toPath().toString());
            }
        }

        private void carregarDataset() {
            try {
                Path pasta = Paths.get(pathField.getText().trim());
                dataset.load(pasta);
                popularTabelasAPartirDoDataset();
                JOptionPane.showMessageDialog(this, "Dados carregados com sucesso.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Falha ao carregar: " + e.getMessage(),
                        "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        private void salvarDataset() {
            try {
                atualizarDatasetAPartirDasTabelas();
                Path pasta = Paths.get(pathField.getText().trim());
                dataset.save(pasta);
                JOptionPane.showMessageDialog(this, "Arquivos salvos com sucesso.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Falha ao salvar: " + e.getMessage(),
                        "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        private void popularTabelasAPartirDoDataset() {
            limparModel(professoresModel);
            for (ProfessorRow p : dataset.professores.values()) {
                professoresModel.addRow(new Object[] { p.id, p.nome });
            }

            limparModel(cursosModel);
            for (CursoRow c : dataset.cursos.values()) {
                cursosModel.addRow(new Object[] { c.id, c.nome, c.turno });
            }

            limparModel(disciplinasModel);
            for (DisciplinaRow d : dataset.disciplinas) {
                disciplinasModel.addRow(new Object[] {
                        d.id,
                        d.nome,
                        String.valueOf(d.aulasPorSemana),
                        String.valueOf(d.periodo),
                        d.professorId,
                        d.cursoId
                });
            }

            refreshProfessorCombo();
            renderizarMatrizProfessorSelecionado();
        }

        private void atualizarDatasetAPartirDasTabelas() {
            dataset.professores.clear();
            for (int i = 0; i < professoresModel.getRowCount(); i++) {
                String id = texto(professoresModel, i, 0);
                String nome = texto(professoresModel, i, 1);
                if (id.isEmpty() || nome.isEmpty()) {
                    continue;
                }
                dataset.professores.put(id, new ProfessorRow(id, nome));
                dataset.preferencias.computeIfAbsent(id, k -> Dataset.novaMatrizPreferencia());
            }
            dataset.preferencias.keySet().removeIf(id -> !dataset.professores.containsKey(id));

            dataset.cursos.clear();
            for (int i = 0; i < cursosModel.getRowCount(); i++) {
                String id = texto(cursosModel, i, 0);
                String nome = texto(cursosModel, i, 1);
                String turno = texto(cursosModel, i, 2).toUpperCase();
                if (id.isEmpty() || nome.isEmpty() || turno.isEmpty()) {
                    continue;
                }
                dataset.cursos.put(id, new CursoRow(id, nome, turno));
            }

            dataset.disciplinas.clear();
            for (int i = 0; i < disciplinasModel.getRowCount(); i++) {
                String id = texto(disciplinasModel, i, 0);
                String nome = texto(disciplinasModel, i, 1);
                String aulasStr = texto(disciplinasModel, i, 2);
                String periodoStr = texto(disciplinasModel, i, 3);
                String professorId = texto(disciplinasModel, i, 4);
                String cursoId = texto(disciplinasModel, i, 5);
                if (id.isEmpty() || nome.isEmpty() || aulasStr.isEmpty() || periodoStr.isEmpty()
                        || professorId.isEmpty() || cursoId.isEmpty()) {
                    continue;
                }

                int aulas = Integer.parseInt(aulasStr);
                int periodo = Integer.parseInt(periodoStr);
                dataset.disciplinas.add(new DisciplinaRow(id, nome, aulas, periodo, professorId, cursoId));
            }

            refreshProfessorCombo();
        }

        private void refreshProfessorCombo() {
            String selecionado = (String) professorCombo.getSelectedItem();
            professorCombo.removeAllItems();
            dataset.professores.values().stream()
                    .sorted(Comparator.comparing(p -> p.id))
                    .forEach(p -> professorCombo.addItem(p.id + " - " + p.nome));

            if (selecionado != null) {
                for (int i = 0; i < professorCombo.getItemCount(); i++) {
                    if (professorCombo.getItemAt(i).startsWith(selecionado.split(" - ")[0] + " ")) {
                        professorCombo.setSelectedIndex(i);
                        return;
                    }
                }
            }
            if (professorCombo.getItemCount() > 0) {
                professorCombo.setSelectedIndex(0);
            }
        }

        private void renderizarMatrizProfessorSelecionado() {
            String professorId = professorSelecionadoId();
            int[][] matriz = professorId == null ? Dataset.novaMatrizPreferencia()
                    : dataset.preferencias.computeIfAbsent(professorId, k -> Dataset.novaMatrizPreferencia());

            for (int d = 0; d < 5; d++) {
                for (int h = 0; h < 16; h++) {
                    JButton b = matrizBotoes[d][h];
                    int valor = matriz[d][h];
                    b.setText(String.valueOf(valor));
                    aplicarEstiloBotaoPreferencia(b, valor);
                }
            }
        }

        private void resetarProfessorSelecionado() {
            String professorId = professorSelecionadoId();
            if (professorId == null) {
                return;
            }
            dataset.preferencias.put(professorId, Dataset.novaMatrizPreferencia());
            renderizarMatrizProfessorSelecionado();
        }

        private String professorSelecionadoId() {
            Object item = professorCombo.getSelectedItem();
            if (item == null) {
                return null;
            }
            String text = item.toString();
            int idx = text.indexOf(" - ");
            return idx > 0 ? text.substring(0, idx) : text;
        }

        private String texto(DefaultTableModel model, int row, int col) {
            Object v = model.getValueAt(row, col);
            return v == null ? "" : v.toString().trim();
        }

        private void limparModel(DefaultTableModel model) {
            while (model.getRowCount() > 0) {
                model.removeRow(0);
            }
        }

        private void aplicarEstiloBotaoPreferencia(JButton b, int valor) {
            switch (valor) {
                case 0 -> {
                    b.setBackground(new Color(232, 102, 102));
                    b.setForeground(Color.BLACK);
                }
                case 2 -> {
                    b.setBackground(new Color(125, 214, 125));
                    b.setForeground(Color.BLACK);
                }
                default -> {
                    b.setBackground(new Color(225, 225, 225));
                    b.setForeground(Color.BLACK);
                }
            }
        }

        private class AlternarPreferenciaAction extends AbstractAction {
            private final int dia;
            private final int horario;

            AlternarPreferenciaAction(int dia, int horario) {
                this.dia = dia;
                this.horario = horario;
            }

            @Override
            public void actionPerformed(ActionEvent e) {
                String professorId = professorSelecionadoId();
                if (professorId == null) {
                    return;
                }
                int[][] matriz = dataset.preferencias.computeIfAbsent(professorId, k -> Dataset.novaMatrizPreferencia());
                matriz[dia][horario] = proximoValor(matriz[dia][horario]);
                renderizarMatrizProfessorSelecionado();
            }

            private int proximoValor(int atual) {
                return switch (atual) {
                    case 0 -> 1;
                    case 1 -> 2;
                    default -> 0;
                };
            }
        }
    }

    private static class Dataset {
        private final Map<String, ProfessorRow> professores = new LinkedHashMap<>();
        private final Map<String, CursoRow> cursos = new LinkedHashMap<>();
        private final List<DisciplinaRow> disciplinas = new ArrayList<>();
        private final Map<String, int[][]> preferencias = new HashMap<>();

        void load(Path pasta) throws Exception {
            professores.clear();
            cursos.clear();
            disciplinas.clear();
            preferencias.clear();

            readProfessores(pasta.resolve("professores.txt"));
            readCursos(pasta.resolve("cursos.txt"));
            readDisciplinas(pasta.resolve("disciplinas.txt"));
            readPreferencias(pasta.resolve("preferencias_professor.txt"));

            for (String professorId : professores.keySet()) {
                preferencias.computeIfAbsent(professorId, k -> novaMatrizPreferencia());
            }
        }

        void save(Path pasta) throws Exception {
            Files.createDirectories(pasta);

            List<String> profLines = new ArrayList<>();
            profLines.add("# Formato: idProfessor;nomeProfessor");
            for (ProfessorRow p : professores.values()) {
                profLines.add(p.id + ";" + p.nome);
            }
            Files.write(pasta.resolve("professores.txt"), profLines, StandardCharsets.UTF_8);

            List<String> cursoLines = new ArrayList<>();
            cursoLines.add("# Formato: idCurso;nomeCurso;turno (MATUTINO|DIURNO|NOTURNO|INTEGRAL)");
            for (CursoRow c : cursos.values()) {
                cursoLines.add(c.id + ";" + c.nome + ";" + c.turno);
            }
            Files.write(pasta.resolve("cursos.txt"), cursoLines, StandardCharsets.UTF_8);

            List<String> discLines = new ArrayList<>();
            discLines.add("# Formato: idDisciplina;nome;aulasPorSemana;periodo(1-8);idProfessor;idCurso");
            for (DisciplinaRow d : disciplinas) {
                discLines.add(
                        d.id + ";" + d.nome + ";" + d.aulasPorSemana + ";" + d.periodo + ";" + d.professorId + ";"
                                + d.cursoId);
            }
            Files.write(pasta.resolve("disciplinas.txt"), discLines, StandardCharsets.UTF_8);

            List<String> prefLines = new ArrayList<>();
            prefLines.add("# Formato: idProfessor;dia(0-4);horario(0-15);valorPreferencia(0=proibido,1=neutro,2=preferido)");
            for (String professorId : professores.keySet()) {
                int[][] matriz = preferencias.computeIfAbsent(professorId, k -> novaMatrizPreferencia());
                for (int d = 0; d < 5; d++) {
                    for (int h = 0; h < 16; h++) {
                        int valor = matriz[d][h];
                        if (valor != 1) {
                            prefLines.add(professorId + ";" + d + ";" + h + ";" + valor);
                        }
                    }
                }
            }
            Files.write(pasta.resolve("preferencias_professor.txt"), prefLines, StandardCharsets.UTF_8);
        }

        private void readProfessores(Path arquivo) throws Exception {
            if (!Files.exists(arquivo)) {
                return;
            }
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                String[] p = splitLinha(linha);
                if (p == null || p.length != 2) {
                    continue;
                }
                String id = p[0].trim();
                String nome = p[1].trim();
                if (!id.isEmpty()) {
                    professores.put(id, new ProfessorRow(id, nome));
                }
            }
        }

        private void readCursos(Path arquivo) throws Exception {
            if (!Files.exists(arquivo)) {
                return;
            }
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                String[] p = splitLinha(linha);
                if (p == null || p.length != 3) {
                    continue;
                }
                String id = p[0].trim();
                String nome = p[1].trim();
                String turno = p[2].trim().toUpperCase();
                if (!id.isEmpty()) {
                    cursos.put(id, new CursoRow(id, nome, turno));
                }
            }
        }

        private void readDisciplinas(Path arquivo) throws Exception {
            if (!Files.exists(arquivo)) {
                return;
            }
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                String[] p = splitLinha(linha);
                if (p == null || p.length != 6) {
                    continue;
                }
                try {
                    disciplinas.add(new DisciplinaRow(
                            p[0].trim(),
                            p[1].trim(),
                            Integer.parseInt(p[2].trim()),
                            Integer.parseInt(p[3].trim()),
                            p[4].trim(),
                            p[5].trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }

        private void readPreferencias(Path arquivo) throws Exception {
            if (!Files.exists(arquivo)) {
                return;
            }
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                String[] p = splitLinha(linha);
                if (p == null || p.length != 4) {
                    continue;
                }
                try {
                    String professorId = p[0].trim();
                    int dia = Integer.parseInt(p[1].trim());
                    int horario = Integer.parseInt(p[2].trim());
                    int valor = Integer.parseInt(p[3].trim());
                    if (dia < 0 || dia > 4 || horario < 0 || horario > 15 || valor < 0 || valor > 2) {
                        continue;
                    }
                    int[][] matriz = preferencias.computeIfAbsent(professorId, k -> novaMatrizPreferencia());
                    matriz[dia][horario] = valor;
                } catch (NumberFormatException ignored) {
                }
            }
        }

        private String[] splitLinha(String linha) {
            String raw = linha.trim();
            if (raw.isEmpty() || raw.startsWith("#") || raw.startsWith("//")) {
                return null;
            }
            return Arrays.stream(raw.split(";", -1)).map(String::trim).toArray(String[]::new);
        }

        static int[][] novaMatrizPreferencia() {
            int[][] matriz = new int[5][16];
            for (int d = 0; d < 5; d++) {
                Arrays.fill(matriz[d], 1);
            }
            return matriz;
        }
    }

    private static class ProfessorRow {
        private final String id;
        private final String nome;

        ProfessorRow(String id, String nome) {
            this.id = id;
            this.nome = nome;
        }
    }

    private static class CursoRow {
        private final String id;
        private final String nome;
        private final String turno;

        CursoRow(String id, String nome, String turno) {
            this.id = id;
            this.nome = nome;
            this.turno = turno;
        }
    }

    private static class DisciplinaRow {
        private final String id;
        private final String nome;
        private final int aulasPorSemana;
        private final int periodo;
        private final String professorId;
        private final String cursoId;

        DisciplinaRow(String id, String nome, int aulasPorSemana, int periodo, String professorId, String cursoId) {
            this.id = id;
            this.nome = nome;
            this.aulasPorSemana = aulasPorSemana;
            this.periodo = periodo;
            this.professorId = professorId;
            this.cursoId = cursoId;
        }
    }
}