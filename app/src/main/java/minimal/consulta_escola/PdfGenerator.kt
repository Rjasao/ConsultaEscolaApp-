/*
 * Copyright (c) 2025 Ricardo T. Bela. All rights reserved.
 *
 * Este arquivo é parte do projeto Consulta Escola, idealizado e desenvolvido por
 * Arquiteto Master Prof. Ricardo T. Bela.
 *
 * Autor: Arquiteto Master Prof. Ricardo T. Bela
 * Data de Criação: 07/11/2025
 */
package minimal.consulta_escola

import android.text.StaticLayout
import android.text.TextPaint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.*
import android.graphics.Color
import android.graphics.Typeface
import android.content.ContentValues
import android.net.Uri
import android.provider.MediaStore
import minimal.consulta_escola.R

class PdfGenerator(private val context: Context) {

    private val A4_WIDTH = 595
    private val A4_HEIGHT = 842

    private val formBitmap: Bitmap? = BitmapFactory.decodeResource(
        context.resources,
        R.drawable.ficha_modelo
    )

    // --- ✅ INÍCIO: NOVOS "PINCÉIS" (PAINT) ---
    private val paintTextoPreto = Paint().apply {
        color = Color.BLACK
        textSize = 16f // Tamanho da fonte, ajustaremos se necessário
        textAlign = Paint.Align.LEFT
    }

    private val paintTextoVermelho = Paint().apply {
        color = Color.RED // Usaremos vermelho para a data
        textSize = 22f // Um pouco maior para destaque
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) // Negrito
        textAlign = Paint.Align.LEFT
    }
    // --- ✅ FIM: NOVOS "PINCÉIS" (PAINT) ---


    fun gerarPdf(dados: pdf_DadosFormulario) {
        if (formBitmap == null) {
            Toast.makeText(context, "Erro: Imagem do modelo não encontrada.", Toast.LENGTH_LONG).show()
            return
        }

        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        desenharFundo(canvas)
        desenharDados(canvas, dados)

        pdfDocument.finishPage(page)

        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            // 1. Usa o nome do arquivo dinâmico que veio do Fragment
            put(MediaStore.MediaColumns.DISPLAY_NAME, dados.nomeArquivo)
            // 2. Define o tipo do arquivo
            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            // 3. Salva na pasta de Downloads pública
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }

        try {
            // Pede ao sistema para criar o arquivo e nos dá a URI (o endereço) dele
            val uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
            if (uri != null) {
                // Abre um fluxo de saída para escrever no arquivo
                resolver.openOutputStream(uri)?.use { outputStream ->
                    // Escreve o conteúdo do PDF no arquivo
                    pdfDocument.writeTo(outputStream)
                    Toast.makeText(context, "PDF salvo em Downloads como '${dados.nomeArquivo}'", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(context, "Não foi possível criar o arquivo PDF.", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            // Informa ao usuário se algo der errado
            Toast.makeText(context, "Erro ao salvar o PDF: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        } finally {
            // 4. Fecha o documento APÓS tentar salvar
            pdfDocument.close()
        }


    }

    private fun desenharFundo(canvas: Canvas) {

        formBitmap?.let {
            val scaledBitmap = Bitmap.createScaledBitmap(it, A4_WIDTH, A4_HEIGHT, true)
            canvas.drawBitmap(scaledBitmap, 0f, 0f, null)
        }
    }

    // --- ✅ INÍCIO: NOVA FUNÇÃO PARA DESENHAR OS DADOS ---
    private fun desenharDados(canvas: Canvas, dados: pdf_DadosFormulario) {
        // --- MAPEAMENTO DE COORDENADAS ---

        val paintJustificativa = TextPaint().apply {
            color = Color.BLACK
            textSize = 12f // Um bom tamanho para texto longo
            textAlign = Paint.Align.LEFT
        }

        // 2. Define a posição (canto superior esquerdo) e a largura do bloco de texto.
        val x_justificativa = 10f  // Distância da esquerda
        val y_justificativa = 549f // Distância do topo
        val larguraMaximaJustificativa = 590 // Largura máxima antes de quebrar a linha

        // 3. Cria a instância do StaticLayout
        val staticLayout = StaticLayout.Builder.obtain(
            dados.justificativa, // O texto completo
            0, // Início da string
            dados.justificativa.length, // Fim da string
            paintJustificativa, // O "pincel" a ser usado
            larguraMaximaJustificativa // A largura máxima do bloco
        ).build()

        // 4. Prepara o canvas, desenha o bloco de texto e restaura o canvas
        canvas.save() // Salva o estado atual do canvas
        canvas.translate(x_justificativa, y_justificativa) // Move a origem do canvas
        staticLayout.draw(canvas) // Desenha o texto formatado
        canvas.restore() // Restaura o canvas para o estado original


        val paintObservacoes = TextPaint().apply {
            color = Color.BLACK
            textSize = 12f
            textAlign = Paint.Align.LEFT
        }

        // 2. Define a posição e a largura do bloco de observações (Estimativa inicial)
        val x_observacoes = 10f  // Estimativa: um pouco mais para a direita
        val y_observacoes = 617f // Estimativa: mais para baixo
        val larguraMaximaObservacoes = 590 // Estimativa: mesma largura da justificativa

        // 3. Cria a instância do StaticLayout para as observações
        val staticLayoutObservacoes = StaticLayout.Builder.obtain(
            dados.observacoes, // Usando o campo de observações
            0,
            dados.observacoes.length,
            paintObservacoes,
            larguraMaximaObservacoes
        ).build()

        // 4. Desenha o bloco de texto das observações
        canvas.save()
        canvas.translate(x_observacoes, y_observacoes)
        staticLayoutObservacoes.draw(canvas)
        canvas.restore()



        // Verifica se existe pelo menos um usuário na lista
        if (dados.usuarios.isNotEmpty()) {
            val usuario1 = dados.usuarios[0] // Pega o primeiro usuário da lista
            val y_comum_user1 = 138f
            canvas.drawText(usuario1.nome, 89f, y_comum_user1, paintTextoPreto)
            canvas.drawText(usuario1.rf, 343f, y_comum_user1, paintTextoPreto)
            canvas.drawText(usuario1.telefone ?: "", 467f, y_comum_user1, paintTextoPreto)
        }
        if (dados.usuarios.size > 1) {
            val usuario2 = dados.usuarios[1] // Pega o segundo usuário da lista
            val y_comum_user2 = 165f
            canvas.drawText(usuario2.nome, 89f, y_comum_user2, paintTextoPreto)
            canvas.drawText(usuario2.rf, 343f, y_comum_user2, paintTextoPreto)
            canvas.drawText(usuario2.telefone ?: "", 467f, y_comum_user2, paintTextoPreto)
        }
        if (dados.usuarios.size > 2) {
            val usuario3 = dados.usuarios[2] // Pega o terceiro usuário
            val y_comum_user3 = 194.2f
            canvas.drawText(usuario3.nome, 89f, y_comum_user3, paintTextoPreto)
            canvas.drawText(usuario3.rf, 343f, y_comum_user3, paintTextoPreto)
            canvas.drawText(usuario3.telefone ?: "", 467f, y_comum_user3, paintTextoPreto)
        }
        // Verifica se existe um QUARTO usuário na lista
        if (dados.usuarios.size > 3) {
            val usuario4 = dados.usuarios[3] // Pega o quarto usuário
            val y_comum_user4 = 220f
            canvas.drawText(usuario4.nome, 89f, y_comum_user4, paintTextoPreto)
            canvas.drawText(usuario4.rf, 343f, y_comum_user4, paintTextoPreto)
            canvas.drawText(usuario4.telefone ?: "", 467f, y_comum_user4, paintTextoPreto)
        }





        // Verifica qual tipo de percurso foi selecionado
        if (dados.tipoPercurso == TipoPercurso.IDA_E_VOLTA) {
            // Coordenadas para o "X" dentro do parêntese de ( ) IDA E VOLTA
            val x_check_idaevolta = 41f
            val y_check_idaevolta = 268f

            // Aumenta temporariamente o tamanho da fonte e coloca em negrito para o "X"
            paintTextoPreto.textSize = 14f
            paintTextoPreto.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

            canvas.drawText("X", x_check_idaevolta, y_check_idaevolta, paintTextoPreto)

            // Reseta o paint para o padrão para não afetar outros campos
            paintTextoPreto.textSize = 16f
            paintTextoPreto.typeface = Typeface.DEFAULT
        }// --- ✅ NOVO CÓDIGO PARA "SÓ IDA" ---
        else if (dados.tipoPercurso == TipoPercurso.SO_IDA) {
            // Coordenadas para o "X" dentro do parêntese de ( ) SO IDA
            val x_check_soida = 217.1f // Estimativa inicial
            val y_check_soida = 268f // A mesma altura (Y) do "Ida e Volta"

            // Reutiliza a mesma lógica de estilo para o "X"
            paintTextoPreto.textSize = 14f
            paintTextoPreto.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

            canvas.drawText("X", x_check_soida, y_check_soida, paintTextoPreto)

            // Reseta o paint para o padrão
            paintTextoPreto.textSize = 16f
            paintTextoPreto.typeface = Typeface.DEFAULT
        } // --- ✅ INÍCIO DO NOVO CÓDIGO PARA "SÓ VOLTA" ---
        else if (dados.tipoPercurso == TipoPercurso.SO_VOLTA) {
            // Coordenadas para o "X" dentro do parêntese de ( ) SO VOLTA
            val x_check_sovolta = 426f // Estimativa inicial
            val y_check_sovolta = 268f // A mesma altura (Y) dos outros

            // Reutiliza a mesma lógica de estilo para o "X"
            paintTextoPreto.textSize = 14f
            paintTextoPreto.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

            canvas.drawText("X", x_check_sovolta, y_check_sovolta, paintTextoPreto)

            // Reseta o paint para o padrão
            paintTextoPreto.textSize = 16f
            paintTextoPreto.typeface = Typeface.DEFAULT
        }


        // (Futuramente, podemos adicionar 'else if' para SO_IDA e SO_VOLTA aqui)
        // Coordenadas para o campo DATA
        val x_data = 330f
        val y_data = 294.78f
        // Desenhando a data no PDF
        canvas.drawText(dados.data, x_data, y_data, paintTextoVermelho)

        // Coordenadas para o HORÁRIO DE SAÍDA (Estimativa inicial)
        val x_horario_saida = 166f
        val y_horario_saida = 329f
        // Desenhando o horário de saída no PDF com o pincel preto
        canvas.drawText(dados.horarioSaida, x_horario_saida, y_horario_saida, paintTextoPreto)

        // Coordenadas para o HORÁRIO DE RETORNO (Estimativa inicial)
        val x_horario_retorno = 166f
        val y_horario_retorno = 376f
        // Desenhando o horário de retorno no PDF com o pincel preto
        canvas.drawText(dados.horarioRetorno, x_horario_retorno, y_horario_retorno, paintTextoPreto)



// Em PdfGenerator.kt, dentro de desenharDados(...)

// --- ✅ INÍCIO DO CÓDIGO CORRIGIDO PARA DESTINOS ---
        val paintDestinos = TextPaint().apply {
            color = Color.BLACK
            textSize = 12f
            textAlign = Paint.Align.LEFT
        }

// --- Destino 1 ---
        if (dados.destinos.size > 0) { // Usar "> 0" é mais explícito que isNotEmpty()
            val textoDestino1 = dados.destinos[0] ?: "" // Proteção contra nulo

            val x = 84f
            val y = 393.2f
            val largura = 495

            val staticLayout = StaticLayout.Builder.obtain(
                textoDestino1,
                0,
                textoDestino1.length,
                paintDestinos,
                largura
            ).build()

            canvas.save()
            canvas.translate(x, y)
            staticLayout.draw(canvas)
            canvas.restore()
        }

// --- Destino 2 ---
        if (dados.destinos.size > 1) {
            val textoDestino2 = dados.destinos[1] ?: "" // Proteção contra nulo

            val x = 84f
            val y = 422f
            val largura = 495

            val staticLayout = StaticLayout.Builder.obtain(
                textoDestino2,
                0,
                textoDestino2.length,
                paintDestinos,
                largura
            ).build()

            canvas.save()
            canvas.translate(x, y)
            staticLayout.draw(canvas)
            canvas.restore()
        }

// --- Destino 3 ---
        if (dados.destinos.size > 2) {
            val textoDestino3 = dados.destinos[2] ?: "" // Proteção contra nulo

            val x = 84f
            val y = 450.3f
            val largura = 495

            val staticLayout = StaticLayout.Builder.obtain(
                textoDestino3,
                0,
                textoDestino3.length,
                paintDestinos,
                largura
            ).build()

            canvas.save()
            canvas.translate(x, y)
            staticLayout.draw(canvas)
            canvas.restore()
        }

// --- Destino 4 ---
        if (dados.destinos.size > 3) {
            val textoDestino4 = dados.destinos[3] ?: "" // Proteção contra nulo

            val x = 84f
            val y = 479.3f
            val largura = 495

            val staticLayout = StaticLayout.Builder.obtain(
                textoDestino4,
                0,
                textoDestino4.length,
                paintDestinos,
                largura
            ).build()

            canvas.save()
            canvas.translate(x, y)
            staticLayout.draw(canvas)
            canvas.restore()
        }

    }

    private fun salvarArquivo(pdfDocument: PdfDocument) {
        // Usando o MediaStore API, que é a forma moderna e correta de salvar arquivos
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            // Cria um nome de arquivo único com data e hora
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val nomeArquivo = "Requisicao_$timeStamp.pdf"

            put(MediaStore.MediaColumns.DISPLAY_NAME, nomeArquivo)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            // Salva na pasta de Downloads pública
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }

        try {
            // Pede ao sistema para criar o arquivo e nos dá a URI (o endereço) dele
            val uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
            if (uri != null) {
                // Abre um fluxo de saída para escrever no arquivo
                resolver.openOutputStream(uri)?.use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                    Toast.makeText(context, "PDF salvo na pasta Downloads!", Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) {
            // Informa ao usuário se algo der errado
            Toast.makeText(context, "Erro ao salvar o PDF: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }
    // --- ✅ FIM: NOVA FUNÇÃO PARA SALVAR O ARQUIVO ---

    /**
     * Gera o PDF, salva no dispositivo e retorna a URI do arquivo para compartilhamento.
     * Esta é a função a ser usada pelo botão "Enviar PDF".
     *
     * @param dados Os dados do formulário para preencher o PDF.
     * @return A Uri do arquivo salvo em caso de sucesso, ou null em caso de falha.
     */
    fun gerarPdfERetornarUri(dados: pdf_DadosFormulario): Uri? {
        if (formBitmap == null) {
            Toast.makeText(context, "Erro: Imagem do modelo não encontrada.", Toast.LENGTH_LONG).show()
            return null // Retorna nulo em caso de erro
        }

        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        desenharFundo(canvas)
        desenharDados(canvas, dados)

        pdfDocument.finishPage(page)

        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, dados.nomeArquivo)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }

        var fileUri: Uri? = null // Variável para guardar a URI

        try {
            // Pede ao sistema para criar o arquivo e nos dá a URI (o endereço) dele
            val uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { outputStream ->
                    // Escreve o conteúdo do PDF no arquivo
                    pdfDocument.writeTo(outputStream)
                    fileUri = uri // SUCESSO! Guarda a URI na nossa variável.
                }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Erro ao criar PDF para compartilhar: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
            fileUri = null // Garante que será nulo em caso de erro
        } finally {
            // Fecha o documento APÓS tentar salvar
            pdfDocument.close()
        }

        // Retorna a URI (ou nulo se algo deu errado) para o Fragment poder usar
        return fileUri
    }



}
