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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_200_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("droid", "2_14");
					put("droid2", "1_32");
				}},
				new HashMap<>() {{
					put("caller", "1_200");
					put("bearer", "1_194");
					put("jawa", "1_182");
					put("alien", "6_109");
					put("bolt", "1_205");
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
	public void CallerStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("caller").getBlueprint();
		assertEquals("Caller", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(6, card.getDestiny(), scn.epsilon);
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
		assertEquals(Rarity.U2, card.getRarity());
	}

	private VirtualTableScenario Start(boolean bolted) {
		var scn = GetScenario();
		var site = scn.GetDSStartingLocation();
		scn.StartGame();
		scn.MoveCardsToLocation(site, scn.GetDSCard("bearer"), scn.GetLSCard("droid"), scn.GetLSCard("droid2"));
		scn.AttachCardsTo(scn.GetDSCard("bearer"), scn.GetDSCard("caller"));
		if (bolted) scn.AttachCardsTo(scn.GetLSCard("droid"), scn.GetDSCard("bolt"));
		scn.SkipToDSTurn(Phase.CONTROL);
		return scn;
	}

	@Test
	public void CallerStealsDroidWithRestrainingBoltAndReturnsTheBolt() {
		var scn = Start(true);
		var droid = scn.GetLSCard("droid");
		scn.DSUseCardAction(scn.GetDSCard("caller"), "Steal droid");
		assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("droid2")));
		scn.DSChooseCard(droid);
		scn.PassAllResponses();
		assertEquals(VirtualTableScenario.DS, droid.getOwner());
		assertAtLocation(scn.GetDSStartingLocation(), droid);
		assertInHand(scn.GetDSCard("bolt"));
		scn.SkipToPhase(Phase.DEPLOY);
		assertEquals(VirtualTableScenario.LS, scn.GetLSCard("droid2").getOwner());
	}

	@Test
	public void CallerNeedsRestrainingBoltOnDroid() {
		var scn = Start(false);
		assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("caller")));
	}

	@Test
	public void CallerDeploysOnlyOnNamedCharacters() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bearer"), scn.GetDSCard("jawa"), scn.GetDSCard("alien"));
		scn.MoveCardsToDSHand(scn.GetDSCard("caller"));
		scn.SkipToDSTurn(Phase.DEPLOY);
		scn.DSDeployCard(scn.GetDSCard("caller"));
		assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("bearer"), scn.GetDSCard("jawa")));
		assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("alien")));
		scn.DSChooseCard(scn.GetDSCard("jawa"));
		scn.PassAllResponses();
		assertTrue(scn.IsAttachedTo(scn.GetDSCard("jawa"), scn.GetDSCard("caller")));
	}
}
