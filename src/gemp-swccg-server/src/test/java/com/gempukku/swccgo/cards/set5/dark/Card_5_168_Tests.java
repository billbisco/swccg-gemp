package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_168_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("jek", "1_13");
					put("luke", "1_19");
					put("milk", "2_46");
				}},
				new HashMap<>() {{
					put("site", "5_168");
					put("vader", "1_168");
					put("trooper", "1_194");
					put("blaster", "1_311");
					put("tie", "1_304");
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
	public void DiningRoomStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("site").getBlueprint();
		assertEquals("Cloud City: Dining Room", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(0, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.SITE, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.LOCATION);
		}});
		assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
		assertEquals(0, card.getIconCount(Icon.LIGHT_FORCE));
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.CLOUD_CITY);
			add(Icon.DARK_FORCE);
			add(Icon.INTERIOR_SITE);
			add(Icon.MOBILE);
			add(Icon.SCOMP_LINK);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.CLOUD_CITY_LOCATION);
		}});
		assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
		assertEquals(Rarity.R, card.getRarity());
	}

	@Test
	public void DiningRoomLetsDarkSideDeployCharactersAndWeaponsAsReact() {
		var scn = GetScenario();
		var site = scn.GetDSCard("site");
		var vader = scn.GetDSCard("vader");
		scn.StartGame();
		scn.MoveLocationToTable(site);
		scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.DSActivateForceCheat(8);
		scn.MoveCardsToDSHand(vader, scn.GetDSCard("blaster"), scn.GetDSCard("tie"));
		scn.SkipToLSTurn(Phase.BATTLE);
		scn.LSInitiateBattle(site);
		for (int i = 0; i < 6 && !(scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable("react")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
		scn.DSChooseAction("react");
		assertTrue(scn.DSHasCardChoicesAvailable(vader, scn.GetDSCard("blaster")));
		assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("tie")));
		scn.DSChooseCard(vader);
		scn.PassAllResponses();
		assertAtLocation(site, vader);
		assertTrue(scn.IsParticipatingInBattle(vader));
	}

	private int ActivatedWithBlueMilk(boolean control) {
		var scn = GetScenario();
		var site = scn.GetDSCard("site");
		scn.StartGame();
		scn.MoveLocationToTable(site);
		if (control) scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
		scn.SkipToLSTurn(Phase.CONTROL);
		scn.MoveCardsToLSHand(scn.GetLSCard("milk"));
		scn.SkipToPhase(Phase.DEPLOY);
		int force = scn.GetLSForcePileCount();
		scn.LSPlayCard(scn.GetLSCard("milk"));
		scn.LSChoose("Light");
		scn.PassAllResponses();
		return scn.GetLSForcePileCount() - force;
	}

	private int JekCost(boolean here) {
		var scn = GetScenario();
		var jek = scn.GetLSCard("jek");
		var site = scn.GetDSCard("site");
		scn.StartGame();
		scn.MoveLocationToTable(site);
		scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
		scn.MoveCardsToLSHand(jek);
		scn.SkipToLSTurn(Phase.DEPLOY);
		int force = scn.GetLSForcePileCount();
		scn.LSDeployCard(jek);
		scn.LSChooseCard(here ? site : scn.GetLSStartingLocation());
		scn.PassAllResponses();
		assertInZone(Zone.AT_LOCATION, jek);
		return force - scn.GetLSForcePileCount();
	}

	@Test
	public void DiningRoomMakesJekDeployMinusTwo() {
		assertEquals(0, JekCost(true));
		assertEquals(2, JekCost(false));
	}

	@Test
	public void DiningRoomDoublesBlueMilkWhenLightSideControls() {
		assertEquals(2, ActivatedWithBlueMilk(true));
		assertEquals(1, ActivatedWithBlueMilk(false));
	}
}
