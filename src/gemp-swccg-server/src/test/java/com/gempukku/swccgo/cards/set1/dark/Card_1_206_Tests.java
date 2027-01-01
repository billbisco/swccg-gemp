package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_206_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("luke", "1_19");
				}},
				new HashMap<>() {{
					put("pack", "1_206");
					put("trooper", "1_194");
					put("vader", "1_168");
					put("rifle", "1_312");
					put("blaster", "1_311");
					put("dbc", "1_284");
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
	public void StormtrooperBackpackStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("pack").getBlueprint();
		assertEquals("Stormtrooper Backpack", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(5, card.getDestiny(), scn.epsilon);
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.DEVICE);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.DEVICE);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.DEPLOYS_ON_CHARACTERS);
		}});
		assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
		assertEquals(Rarity.C2, card.getRarity());
	}

	@Test
	public void StormtrooperBackpackDeploysOnlyOnYourTrooper() {
		var scn = GetScenario();
		var site = scn.GetDSStartingLocation();
		scn.StartGame();
		scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetDSCard("vader"));
		scn.MoveCardsToDSHand(scn.GetDSCard("pack"));
		scn.SkipToDSTurn(Phase.DEPLOY);
		scn.DSDeployCard(scn.GetDSCard("pack"));
		assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
		scn.DSChooseCard(scn.GetDSCard("trooper"));
		scn.PassAllResponses();
		assertTrue(scn.IsAttachedTo(scn.GetDSCard("trooper"), scn.GetDSCard("pack")));
	}

	private boolean SecondWeaponMayFire(boolean withBackpack) {
		var scn = GetScenario();
		var site = scn.GetDSStartingLocation();
		var trooper = scn.GetDSCard("trooper");
		var luke = scn.GetLSCard("luke");
		scn.StartGame();
		scn.MoveCardsToLocation(site, trooper, luke);
		scn.AttachCardsTo(trooper, scn.GetDSCard("blaster"), scn.GetDSCard("rifle"));
		if (withBackpack) scn.AttachCardsTo(trooper, scn.GetDSCard("pack"));
		scn.SkipToDSTurn();
		scn.DSActivateForceCheat(6);
		scn.SkipToPhase(Phase.BATTLE);
		scn.DSInitiateBattle(site);
		scn.PassAllResponses();
		scn.DSUseCardAction(scn.GetDSCard("blaster"));
		scn.DSChooseCard(luke);
		scn.PrepareDSDestiny(1);
		scn.PassAllResponses();
		scn.LSPass();
		assertTrue(scn.AwaitingDSWeaponsSegmentActions());
		return scn.DSCardActionAvailable(scn.GetDSCard("rifle"));
	}

	@Test
	public void StormtrooperBackpackLetsTrooperUseAnyNumberOfWeapons() {
		assertTrue(SecondWeaponMayFire(true));
		assertFalse(SecondWeaponMayFire(false));
	}

	@Test
	public void StormtrooperBackpackMakesTrooperImmuneToAttritionLessThanThreeAtPlanetSite() {
		var scn = GetScenario();
		var trooper = scn.GetDSCard("trooper");
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetDSCard("dbc"));
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
		scn.AttachCardsTo(trooper, scn.GetDSCard("pack"));
		assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), trooper), scn.epsilon);
		//Death Star is no planet
		scn.MoveCardsToLocation(scn.GetDSCard("dbc"), trooper);
		assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), trooper), scn.epsilon);
	}
}
