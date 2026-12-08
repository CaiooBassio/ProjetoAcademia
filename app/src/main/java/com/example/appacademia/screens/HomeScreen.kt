package com.example.appacademia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val FundoHome = Color(0xFF10110F)
private val VerdeHome = Color(0xFFB7F34A)
private val BrancoHome = Color.White
private val CinzaHome = Color(0xFF242620)

@Composable
fun HomeScreen(
    nomeUsuario: String = "Usuário",
    onTreinosClick: () -> Unit = {},
    onEvolucaoClick: () -> Unit = {},
    onPerfilClick: () -> Unit = {},
    onSobreAcademiaClick: () -> Unit = {},
    rotina: RotinaState = RotinaState(),
    onRecarregarRotina: () -> Unit = {}
) {
    val concluidos = rotina.daSemana()
    val meta = rotina.meta
    val hoje = rotina.hoje.dayOfWeek.value
    val treinadosHoje = concluidos.filter { it.dia == rotina.hoje.toString() }
    val treinosHoje = rotina.dias.filter { it.diaDaSemana == hoje }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoHome)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(22.dp)
    ) {

        // CABEÇALHO

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "GYMTRACK",
                    color = VerdeHome,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = "SEU TREINO. SUA EVOLUÇÃO.",
                    color = Color.LightGray,
                    fontSize = 9.sp,
                    letterSpacing = 1.5.sp
                )
            }

            Text(
                text = "GT",
                color = FundoHome,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(VerdeHome, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(35.dp))

        // SAUDAÇÃO

        Text(
            text = "Olá, $nomeUsuario!",
            color = BrancoHome,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Pronto para superar seus limites?",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        // RESUMO SEMANAL

        Text(
            text = "SUA SEMANA",
            color = BrancoHome,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            onClick = onTreinosClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = CinzaHome
            )
        ) {
            if (rotina.carregando || rotina.erro != null) {
                Column(Modifier.padding(20.dp)) {
                    EstadoDaRotina(rotina, onRecarregarRotina)
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "TREINOS CONCLUÍDOS",
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = concluidos.size.toString(),
                                color = VerdeHome,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.ExtraBold
                            )

                            if (meta != null) {
                                Text(
                                    text = " / $meta treinos",
                                    color = BrancoHome,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(start = 5.dp, bottom = 7.dp)
                                )
                            }
                        }

                        Text(
                            text = if (meta == null) "Meta semanal ainda não definida" else "Meta semanal",
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )
                    }

                    if (meta != null) {
                        val percentual = (100L * concluidos.size / meta).coerceAtMost(100L)
                        Text(
                            text = "$percentual%",
                            color = VerdeHome,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // TREINO DE HOJE

        Text(
            text = "TREINO DE HOJE",
            color = BrancoHome,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = VerdeHome
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = DiasDaSemana[hoje - 1].uppercase(),
                    color = FundoHome,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                val mensagemHoje = when {
                    rotina.carregando -> "Carregando treinos…"
                    rotina.erro != null -> "Planejamento indisponível"
                    treinosHoje.isEmpty() -> "Nenhum treino planejado"
                    else -> treinosHoje.joinToString("\n") { item ->
                        val concluido = treinadosHoje.any { it.treinoId == item.treinoId }
                        item.treino.nome + if (concluido) " • Concluído" else ""
                    }
                }
                Text(
                    text = mensagemHoje,
                    color = FundoHome,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onTreinosClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FundoHome,
                        contentColor = VerdeHome
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "VER MEUS TREINOS",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // MINHA ROTINA

        Text(
            text = "MINHA ROTINA",
            color = BrancoHome,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            DiasDaSemana.forEachIndexed { indice, dia ->
                val data = rotina.inicioSemana.plusDays(indice.toLong())
                val carregada = !rotina.carregando && rotina.erro == null
                val concluido = carregada && concluidos.any { it.dia == data.toString() }
                val planejado = carregada && rotina.dias.any { it.diaDaSemana == indice + 1 }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (concluido) VerdeHome else CinzaHome,
                            RoundedCornerShape(10.dp)
                        )
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dia.uppercase(),
                        color = if (concluido) FundoHome else BrancoHome,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (concluido) "✓" else if (planejado) "•" else "–",
                        color = if (concluido) FundoHome else Color.LightGray,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // EVOLUÇÃO

        OutlinedButton(
            onClick = onEvolucaoClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = VerdeHome
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                VerdeHome
            )
        ) {
            Text(
                text = "VER MINHA EVOLUÇÃO",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = onPerfilClick, modifier = Modifier.fillMaxWidth()) {
            Text("Meu perfil", color = VerdeHome)
        }

        TextButton(onClick = onSobreAcademiaClick, modifier = Modifier.fillMaxWidth()) {
            Text("Sobre a academia", color = VerdeHome)
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
