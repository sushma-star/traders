package com.example.traders.feature.auth.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

fun formatRupees(amount: Long): String {
    return NumberFormat.getCurrencyInstance(
        Locale("en", "IN")
    ).format(amount)
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {

            Text(
                text = title,
                fontSize = 11.sp,
                color = Color(0xFF718096),
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = Color(0xFF8290A5)
            )
        }
    }
}

@Composable
fun SectionTitle(
    title: String,
    trailing: String = ""
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = 8.dp,
                bottom = 10.dp
            ),
        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF20263B)
        )

        Text(
            text = trailing,
            fontSize = 11.sp,
            color = Color(0xFF5948EF)
        )
    }
}

@Composable
fun ShopBalanceItem(
    shop: ShopBalance
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF7F9FC)
        ),
        shape = RoundedCornerShape(11.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = shop.shopName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF20263B)
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "${shop.owner} • ${shop.phone}",
                    fontSize = 10.sp,
                    color = Color(0xFF7A879D)
                )

                Text(
                    text = shop.location,
                    fontSize = 10.sp,
                    color = Color(0xFF7A879D)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = formatRupees(shop.balance),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFEA3535)
            )
        }
    }
}
