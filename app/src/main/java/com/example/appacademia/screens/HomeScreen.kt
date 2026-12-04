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
    onEvolucaoClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoHome)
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
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = CinzaHome
            )
        ) {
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
                            text = "3",
                            color = VerdeHome,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            text = " / 5 treinos",
                            color = BrancoHome,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(
                                start = 5.dp,
                                bottom = 7.dp
                            )
                        )
                    }

                    Text(
                        text = "Continue mantendo o ritmo!",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }

                Text(
                    text = "60%",
                    color = VerdeHome,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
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
                    text = "QUARTA-FEIRA",
                    color = FundoHome,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Treino de superiores",
                    color = FundoHome,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = "Peito, ombros e tríceps",
                    color = FundoHome,
                    fontSize = 13.sp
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

        val dias = listOf(
            "SEG" to true,
            "TER" to true,
            "QUA" to true,
            "QUI" to false,
            "SEX" to false,
            "SÁB" to false,
            "DOM" to false
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            dias.forEach { (dia, concluido) ->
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
                        text = dia,
                        color = if (concluido) FundoHome else BrancoHome,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (concluido) "✓" else "–",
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

        Spacer(modifier = Modifier.height(20.dp))
    }
}
