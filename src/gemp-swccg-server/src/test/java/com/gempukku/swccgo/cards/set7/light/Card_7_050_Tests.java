package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_7_050_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("wookiee", "7_50");
					put("chewie", "2_3");
					put("bowcaster", "2_77");
					put("strangle", "5_75");
					put("jungle", "1_137");
					put("kash", "215_14");
					put("forest", "8_72");
					put("blaster", "1_152");
				}},
				new HashMap<>() {{
					put("jabba", "6_109");
					put("trooper", "1_194");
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
	public void WookieeStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("wookiee").getBlueprint();
		assertEquals("Wookiee", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(2, card.getDestiny(), scn.epsilon);
		assertEquals(4, card.getDeployCost(), scn.epsilon);
		assertEquals(4, card.getPower(), scn.epsilon);
		assertEquals(1, card.getAbility(), scn.epsilon);
		assertEquals(4, card.getForfeit(), scn.epsilon);
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.ALIEN);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.ALIEN);
			add(Icon.SPECIAL_EDITION);
			add(Icon.WARRIOR);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>());
		assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
		assertEquals(Rarity.F, card.getRarity());
		assertEquals(Species.WOOKIEE, card.getSpecies());
	}

	@Test
	public void WookieeIsPowerPlusOneAtJungleForestAndKashyyykSites() {
		var scn = GetScenario();
		var wookiee = scn.GetLSCard("wookiee");
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wookiee, scn.GetDSCard("jabba"));
		assertEquals(4, scn.GetPower(wookiee));
		for (String site : new String[]{"jungle", "forest", "kash"}) {
			scn.MoveLocationToTable(scn.GetLSCard(site));
			scn.MoveCardsToLocation(scn.GetLSCard(site), wookiee);
			assertEquals(5, scn.GetPower(wookiee));
		}
	}

	@Test
	public void WookieeIsPowerPlusOneAtSameSiteAsImperial() {
		var scn = GetScenario();
		var wookiee = scn.GetLSCard("wookiee");
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetLSCard("jungle"));
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wookiee);
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
		assertEquals(4, scn.GetPower(wookiee));
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
		assertEquals(5, scn.GetPower(wookiee));
		//both bonuses together
		scn.MoveCardsToLocation(scn.GetLSCard("jungle"), wookiee, scn.GetDSCard("trooper"));
		assertEquals(6, scn.GetPower(wookiee));
	}

	private Zone ZoneOfStranglePlayed(boolean withWookiee) {
		var scn = GetScenario();
		var site = scn.GetLSStartingLocation();
		scn.StartGame();
		scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetDSCard("jabba"));
		if (withWookiee) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("wookiee"));
		scn.MoveCardsToLSHand(scn.GetLSCard("strangle"));
		scn.SkipToLSTurn();
		scn.LSActivateForceCheat(3);
		scn.SkipToPhase(Phase.CONTROL);
		scn.LSPlayCard(scn.GetLSCard("strangle"));
		scn.LSChooseCard(scn.GetDSCard("jabba"));
		if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("chewie"))) scn.LSChooseCard(scn.GetLSCard("chewie"));
		scn.PassAllResponses();
		return scn.GetLSCard("strangle").getZone();
	}

	@Test
	public void WookieeMakesWookieeStrangleUsedInterrupt() {
		assertEquals(Zone.TOP_OF_USED_PILE, ZoneOfStranglePlayed(true));
		assertEquals(Zone.TOP_OF_LOST_PILE, ZoneOfStranglePlayed(false));
	}

	@Test
	public void WookieeDeploysAndFiresBowcasterForOneForce() {
		var scn = GetScenario();
		var site = scn.GetLSStartingLocation();
		var bowcaster = scn.GetLSCard("bowcaster");
		var wookiee = scn.GetLSCard("wookiee");
		var jabba = scn.GetDSCard("jabba");
		scn.StartGame();
		scn.MoveCardsToLocation(site, wookiee, jabba);
		scn.MoveCardsToLSHand(bowcaster);
		scn.SkipToLSTurn();
		scn.LSActivateForceCheat(6);
		scn.SkipToPhase(Phase.DEPLOY);
		int force = scn.GetLSForcePileCount();
		scn.LSDeployCard(bowcaster);
		scn.LSChooseCard(wookiee);
		scn.PassAllResponses();
		assertTrue(scn.IsAttachedTo(wookiee, bowcaster));
		//power 4 would make X = 3
		assertEquals(force - 1, scn.GetLSForcePileCount());
		scn.SkipToPhase(Phase.BATTLE);
		scn.LSInitiateBattle(site);
		scn.PassAllResponses();
		force = scn.GetLSForcePileCount();
		scn.LSUseCardAction(bowcaster);
		if (scn.LSHasCardChoiceAvailable(jabba)) scn.LSChooseCard(jabba);
		scn.PrepareLSDestiny(5);
		scn.PassAllResponses();
		assertEquals(force - 1, scn.GetLSForcePileCount());
		assertTrue(jabba.isHit());
	}

	@Test
	public void WookieeAddsThreeToDestinyOfYourBowcasters() {
		var scn = GetScenario();
		scn.StartGame();
		assertEquals(2, scn.GetDestiny(scn.GetLSCard("bowcaster")));
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wookiee"));
		assertEquals(5, scn.GetDestiny(scn.GetLSCard("bowcaster")));
		assertEquals(3, scn.GetDestiny(scn.GetLSCard("blaster")));
	}
}
