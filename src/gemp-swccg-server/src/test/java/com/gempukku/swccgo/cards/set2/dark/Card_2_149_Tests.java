package com.gempukku.swccgo.cards.set2.dark;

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

public class Card_2_149_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("crawler", "1_150");
					put("jawa", "1_12");
					put("trooper", "1_28");
				}},
				new HashMap<>() {{
					put("site", "2_149");
					put("crawler", "1_309");
					put("jawa", "1_182");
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
	public void DroidJunkheapStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("site").getBlueprint();
		assertEquals("Sandcrawler: Droid Junkheap", card.getTitle());
		assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(0, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.SITE, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.LOCATION);
		}});
		assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
		assertEquals(0, card.getIconCount(Icon.LIGHT_FORCE));
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.A_NEW_HOPE);
			add(Icon.INTERIOR_SITE);
			add(Icon.VEHICLE_SITE);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.SANDCRAWLER_SITE);
		}});
		assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
		assertEquals(Rarity.R1, card.getRarity());
	}

	private VirtualTableScenario Start() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("crawler"));
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.MoveCardsToDSHand(scn.GetDSCard("site"));
		scn.SkipToPhase(Phase.DEPLOY);
		assertTrue(scn.DSDeployAvailable(scn.GetDSCard("site")));
		scn.DSDeployCard(scn.GetDSCard("site"));
		scn.PassAllResponses();
		assertInZone(Zone.LOCATIONS, scn.GetDSCard("site"));
		return scn;
	}

	@Test
	public void DroidJunkheapNeedsYourSandcrawler() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("crawler"));
		scn.MoveCardsToDSHand(scn.GetDSCard("site"));
		scn.SkipToDSTurn(Phase.DEPLOY);
		assertFalse(scn.DSDeployAvailable(scn.GetDSCard("site")));
	}

	@Test
	public void DroidJunkheapMakesEachJawaForfeitPlusTwo() {
		var scn = Start();
		var site = scn.GetDSCard("site");
		scn.MoveCardsToLocation(site, scn.GetDSCard("jawa"), scn.GetLSCard("jawa"), scn.GetDSCard("trooper"));
		assertEquals(3, scn.GetForfeit(scn.GetDSCard("jawa")));
		assertEquals(3, scn.GetForfeit(scn.GetLSCard("jawa")));
		assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper")));
	}

	@Test
	public void DroidJunkheapHasNighttimeConditions() {
		var scn = Start();
		assertTrue(scn.IsNighttimeAt(scn.GetDSCard("site")));
		assertFalse(scn.IsNighttimeAt(scn.GetDSStartingLocation()));
	}

	@Test
	public void DroidJunkheapLetsOpponentsCharactersEnterForOneForce() {
		var scn = Start();
		var trooper = scn.GetLSCard("trooper");
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
		scn.SkipToLSTurn(Phase.MOVE);
		int force = scn.GetLSForcePileCount();
		assertTrue(scn.LSCardActionAvailable(trooper, "Enter"));
		scn.LSUseCardAction(trooper, "Enter");
		scn.LSChooseCard(scn.GetDSCard("site"));
		scn.PassAllResponses();
		assertAtLocation(scn.GetDSCard("site"), trooper);
		assertEquals(force - 1, scn.GetLSForcePileCount());
	}
}
