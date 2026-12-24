package com.gempukku.swccgo.cards.set1.light;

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

public class Card_1_034_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("caller", "1_34");
					put("bearer", "1_28");
					put("jawa", "1_12");
					put("alien", "112_5");
					put("bolt", "1_38");
				}},
				new HashMap<>() {{
					put("droid", "1_197");
					put("droid2", "1_175");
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
		var card = scn.GetLSCard("caller").getBlueprint();
		assertEquals("Caller", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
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
		var site = scn.GetLSStartingLocation();
		scn.StartGame();
		scn.MoveCardsToLocation(site, scn.GetLSCard("bearer"), scn.GetDSCard("droid"), scn.GetDSCard("droid2"));
		scn.AttachCardsTo(scn.GetLSCard("bearer"), scn.GetLSCard("caller"));
		if (bolted) scn.AttachCardsTo(scn.GetDSCard("droid"), scn.GetLSCard("bolt"));
		scn.SkipToLSTurn(Phase.CONTROL);
		return scn;
	}

	@Test
	public void CallerStealsDroidWithRestrainingBoltAndReturnsTheBolt() {
		var scn = Start(true);
		var droid = scn.GetDSCard("droid");
		scn.LSUseCardAction(scn.GetLSCard("caller"), "Steal droid");
		assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("droid2")));
		scn.LSChooseCard(droid);
		scn.PassAllResponses();
		assertEquals(VirtualTableScenario.LS, droid.getOwner());
		assertAtLocation(scn.GetLSStartingLocation(), droid);
		assertInHand(scn.GetLSCard("bolt"));
		scn.SkipToPhase(Phase.DEPLOY);
		assertEquals(VirtualTableScenario.DS, scn.GetDSCard("droid2").getOwner());
	}

	@Test
	public void CallerNeedsRestrainingBoltOnDroid() {
		var scn = Start(false);
		assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("caller")));
	}

	@Test
	public void CallerDeploysOnlyOnNamedCharacters() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bearer"), scn.GetLSCard("jawa"), scn.GetLSCard("alien"));
		scn.MoveCardsToLSHand(scn.GetLSCard("caller"));
		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSDeployCard(scn.GetLSCard("caller"));
		assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("bearer"), scn.GetLSCard("jawa")));
		assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("alien")));
		scn.LSChooseCard(scn.GetLSCard("jawa"));
		scn.PassAllResponses();
		assertTrue(scn.IsAttachedTo(scn.GetLSCard("jawa"), scn.GetLSCard("caller")));
	}
}
