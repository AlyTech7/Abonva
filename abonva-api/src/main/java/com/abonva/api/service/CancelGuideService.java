package com.abonva.api.service;

import com.abonva.api.dto.ChargeDtos.CancelGuide;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CancelGuideService {

	private static final List<CancelGuide> GUIDES = List.of(
			new CancelGuide(
					"Netflix",
					"https://www.netflix.com/cancelplan",
					List.of(
							"Entra en Cuenta → Plan de suscripción",
							"Pulsa Cancelar suscripción",
							"Confirma; mantienes acceso hasta el fin del periodo pagado"),
					"""
							Asunto: Cancelación de suscripción Netflix

							Hola,
							Solicito la cancelación de mi suscripción a Netflix asociada a este correo.
							Confirmo que no deseo renovación automática al finalizar el periodo actual.
							Gracias."""),
			new CancelGuide(
					"Spotify",
					"https://www.spotify.com/account/subscription/",
					List.of(
							"Abre Cuenta → Tu plan",
							"Elige Cancelar Premium (o Cambiar a Free)",
							"Confirma; Premium sigue hasta la fecha de cobro"),
					"""
							Asunto: Baja de Spotify Premium

							Hola,
							Quiero cancelar Spotify Premium en esta cuenta y pasar a Free al terminar el ciclo.
							Por favor confirmen la fecha en la que deja de cobrarse.
							Gracias."""),
			new CancelGuide(
					"Adobe",
					"https://account.adobe.com/plans",
					List.of(
							"Entra en Planes y productos",
							"Gestionar plan → Cancelar plan",
							"Si es anual, revisa penalización; guarda el correo de confirmación"),
					"""
							Asunto: Cancelación plan Adobe

							Hola,
							Solicito cancelar mi plan Adobe Creative Cloud / suscripción asociada a este correo.
							No deseo renovación. Indiquen la fecha de fin de servicio y cargos pendientes.
							Gracias."""),
			new CancelGuide(
					"Disney+",
					"https://www.disneyplus.com/account",
					List.of(
							"Cuenta → Suscripción",
							"Cancelar suscripción",
							"Confirma el email de baja"),
					"""
							Asunto: Cancelación Disney+

							Hola,
							Cancelo mi suscripción a Disney+ en esta cuenta. Sin renovación automática.
							Gracias."""),
			new CancelGuide(
					"YouTube Premium",
					"https://www.youtube.com/paid_memberships",
					List.of(
							"Abre Membresías de pago en YouTube",
							"Administrar membresía → Cancelar",
							"Confirma"),
					"""
							Asunto: Baja YouTube Premium

							Hola,
							Solicito cancelar YouTube Premium / Music asociados a esta cuenta Google.
							Gracias."""));

	public List<CancelGuide> all() {
		return GUIDES;
	}

	public Optional<CancelGuide> findForSubscriptionName(String name) {
		if (name == null || name.isBlank()) {
			return Optional.empty();
		}
		String lower = name.toLowerCase(Locale.ROOT);
		return GUIDES.stream()
				.filter(g -> lower.contains(g.service().toLowerCase(Locale.ROOT))
						|| g.service().toLowerCase(Locale.ROOT).contains(lower))
				.findFirst();
	}
}
