package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_5_164_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("xwing", "1_146");
					put("luke", "1_19");
					put("jek", "1_13");
				}},
				new HashMap<>() {{
					put("bespin", "5_164");
					put("tie", "1_304");
					put("trooper", "1_194");
					put("jabba", "6_109");
				}},
				20,
				20,
				StartingSetup.DefaultLSGroundLocation,
				StartingSetup.DefaultDSGroundLocation,
				StartingSetup.NoLSStartingInterrupts,
				StartingSetup.NoDSStartingInterrupts,
				StartingSetup.NoLSShields,
				StartingSetup.NoDSShields,
				VirtualTableScenario.Open
		);
	}

	@Test
	public void BespinStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("bespin").getBlueprint();
		assertEquals("Bespin", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(0, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.LOCATION);
		}});
		assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
		assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.CLOUD_CITY);
			add(Icon.DARK_FORCE);
			add(Icon.PLANET);
			add(Icon.LIGHT_FORCE);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>());
		assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
		assertEquals(Rarity.U, card.getRarity());
		assertEquals(6, card.getParsec());
	}

	private int CostOfJek(String controller, boolean cloudCity) {
		var scn = GetScenario();
		var jek = scn.GetLSCard("jek");
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetDSCard("bespin"));
		if (controller.equals("light")) scn.MoveCardsToLocation(scn.GetDSCard("bespin"), scn.GetLSCard("xwing"));
		if (controller.equals("dark")) scn.MoveCardsToLocation(scn.GetDSCard("bespin"), scn.GetDSCard("tie"));
		scn.MoveCardsToLSHand(jek);
		scn.SkipToLSTurn();
		scn.LSActivateForceCheat(3);
		scn.SkipToPhase(Phase.DEPLOY);
		int force = scn.GetLSForcePileCount();
		scn.LSDeployCard(jek);
		scn.LSChooseCard(cloudCity ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation());
		scn.PassAllResponses();
		assertInZone(Zone.AT_LOCATION, jek);
		return force - scn.GetLSForcePileCount();
	}

	@Test
	public void BespinMakesOpponentsCharactersDeployPlusOneToCloudCityWhenDarkSideControls() {
		assertEquals(3, CostOfJek("dark", true));
		assertEquals(2, CostOfJek("dark", false));
	}

	@Test
	public void BespinMakesLightSideCharactersDeployMinusOneToCloudCityWhenLightSideControls() {
		assertEquals(1, CostOfJek("light", true));
		assertEquals(2, CostOfJek("light", false));
		assertEquals(2, CostOfJek("nobody", true));
	}

	@Test
	public void BespinDoesNotChangeDarkSideDeployCost() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetDSCard("bespin"));
		scn.MoveCardsToLocation(scn.GetDSCard("bespin"), scn.GetDSCard("tie"));
		scn.MoveCardsToDSHand(scn.GetDSCard("jabba"));
		scn.SkipToDSTurn();
		scn.DSActivateForceCheat(8);
		scn.SkipToPhase(Phase.DEPLOY);
		int force = scn.GetDSForcePileCount();
		scn.DSDeployCard(scn.GetDSCard("jabba"));
		scn.DSChooseCard(scn.GetLSStartingLocation());
		scn.PassAllResponses();
		assertEquals(force - 6, scn.GetDSForcePileCount());
	}
}
