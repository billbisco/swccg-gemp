package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_122_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("honor", "9_33");
					put("trooper", "1_28");
				}},
				new HashMap<>() {{
					put("tikkes", "12_122");
					put("senate", "12_167");
					put("vader", "1_168");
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
	public void TikkesStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("tikkes").getBlueprint();
		assertEquals("Tikkes", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(2, card.getDestiny(), scn.epsilon);
		assertEquals(3, card.getDeployCost(), scn.epsilon);
		assertEquals(2, card.getPower(), scn.epsilon);
		assertEquals(3, card.getAbility(), scn.epsilon);
		assertEquals(6, card.getForfeit(), scn.epsilon);
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.REPUBLIC);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.REPUBLIC);
			add(Icon.CORUSCANT);
			add(Icon.EPISODE_I);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.SENATOR);
		}});
		assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
		assertEquals(Rarity.C, card.getRarity());
		assertEquals(2, card.getPolitics(), scn.epsilon);
		assertEquals(Species.QUARREN, card.getSpecies());
	}

	private int Generation(boolean majority) {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetDSCard("senate"));
		scn.MoveCardsToLocation(majority ? scn.GetDSCard("senate") : scn.GetLSStartingLocation(), scn.GetDSCard("tikkes"));
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
		return (int) scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSStartingLocation(), VirtualTableScenario.DS);
	}

	@Test
	public void TikkesAddsTwoToForceGenerationAtBattlegroundYouControlWhileInSenateMajority() {
		assertEquals(Generation(false) + 2, Generation(true));
	}

	@Test
	public void TikkesSuspendsHonorOfTheJediWhileInSenateMajority() {
		var scn = GetScenario();
		var honor = scn.GetLSCard("honor");
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetDSCard("senate"));
		scn.MoveCardsToLSSideOfTable(honor);
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tikkes"));
		scn.SkipToLSTurn(Phase.CONTROL);
		assertFalse(honor.isSuspended());
		scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("tikkes"));
		scn.SkipToPhase(Phase.DEPLOY);
		assertTrue(honor.isSuspended());
	}

	@Test
	public void TikkesDrawsBottomCardOfForcePileOnceDuringYourDeployPhase() {
		var scn = GetScenario();
		var tikkes = scn.GetDSCard("tikkes");
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tikkes);
		scn.SkipToDSTurn(Phase.CONTROL);
		assertFalse(scn.DSCardActionAvailable(tikkes));
		scn.SkipToPhase(Phase.DEPLOY);
		var bottom = (PhysicalCardImpl) scn.GetDSForcePile().get(scn.GetDSForcePileCount() - 1);
		scn.DSUseCardAction(tikkes);
		scn.PassAllResponses();
		assertInHand(bottom);
		scn.LSPass();
		assertTrue(scn.AwaitingDSDeployPhaseActions());
		assertFalse(scn.DSCardActionAvailable(tikkes));
	}
}
