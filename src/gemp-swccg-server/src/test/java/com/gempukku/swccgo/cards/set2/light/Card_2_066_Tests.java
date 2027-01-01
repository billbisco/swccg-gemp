package com.gempukku.swccgo.cards.set2.light;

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

public class Card_2_066_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("site", "2_66");
					put("crawler", "1_150");
					put("jawa", "1_12");
					put("trooper", "1_28");
				}},
				new HashMap<>() {{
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
	public void LoadingBayStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("site").getBlueprint();
		assertEquals("Sandcrawler: Loading Bay", card.getTitle());
		assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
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
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("crawler"));
		scn.SkipToLSTurn(Phase.CONTROL);
		scn.MoveCardsToLSHand(scn.GetLSCard("site"));
		scn.SkipToPhase(Phase.DEPLOY);
		assertTrue(scn.LSDeployAvailable(scn.GetLSCard("site")));
		scn.LSDeployCard(scn.GetLSCard("site"));
		scn.PassAllResponses();
		assertInZone(Zone.LOCATIONS, scn.GetLSCard("site"));
		return scn;
	}

	@Test
	public void LoadingBayNeedsYourSandcrawler() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("crawler"));
		scn.MoveCardsToLSHand(scn.GetLSCard("site"));
		scn.SkipToLSTurn(Phase.DEPLOY);
		assertFalse(scn.LSDeployAvailable(scn.GetLSCard("site")));
	}

	@Test
	public void LoadingBayMakesEachJawaForfeitPlusTwo() {
		var scn = Start();
		var site = scn.GetLSCard("site");
		scn.MoveCardsToLocation(site, scn.GetLSCard("jawa"), scn.GetDSCard("jawa"), scn.GetLSCard("trooper"));
		assertEquals(3, scn.GetForfeit(scn.GetLSCard("jawa")));
		assertEquals(3, scn.GetForfeit(scn.GetDSCard("jawa")));
		assertEquals(2, scn.GetForfeit(scn.GetLSCard("trooper")));
	}

	@Test
	public void LoadingBayHasNighttimeConditions() {
		var scn = Start();
		assertTrue(scn.IsNighttimeAt(scn.GetLSCard("site")));
		assertFalse(scn.IsNighttimeAt(scn.GetDSStartingLocation()));
	}

	@Test
	public void LoadingBayLetsOpponentsCharactersEnterForOneForce() {
		var scn = Start();
		var trooper = scn.GetDSCard("trooper");
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
		scn.SkipToDSTurn(Phase.MOVE);
		int force = scn.GetDSForcePileCount();
		assertTrue(scn.DSCardActionAvailable(trooper, "Enter"));
		scn.DSUseCardAction(trooper, "Enter");
		scn.DSChooseCard(scn.GetLSCard("site"));
		scn.PassAllResponses();
		assertAtLocation(scn.GetLSCard("site"), trooper);
		assertEquals(force - 1, scn.GetDSForcePileCount());
	}
}
