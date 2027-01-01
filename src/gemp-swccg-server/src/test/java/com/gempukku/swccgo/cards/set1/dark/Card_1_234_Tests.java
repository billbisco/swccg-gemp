package com.gempukku.swccgo.cards.set1.dark;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_234_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("effect", "1_62");
					put("sense", "1_109");
					put("opponent", "1_21");
				}},
				new HashMap<>() {{
					put("alter", "1_234");
					put("alter2", "1_234");
					put("strong", "6_109");
					put("weak", "1_194");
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
	public void AlterStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("alter").getBlueprint();
		assertEquals("Alter", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(4, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.USED, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.INTERRUPT);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.INTERRUPT);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>());
		assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
		assertEquals(Rarity.U1, card.getRarity());
	}

	private VirtualTableScenario StartWithEffectOnTable() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("strong"), scn.GetDSCard("weak"));
		scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetLSCard("effect"));
		scn.MoveCardsToDSHand(scn.GetDSCard("alter"), scn.GetDSCard("alter2"));
		return scn;
	}

	private void PlayAlter(VirtualTableScenario scn, String character, int destiny) {
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.DSPlayCard(scn.GetDSCard("alter"));
		scn.DSChooseCard(scn.GetLSCard("effect"));
		assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("strong")));
		assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("weak")));
		scn.DSChooseCard(scn.GetDSCard(character));
		scn.PrepareDSDestiny(destiny);
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("alter"));
	}

	@Test
	public void AlterCancelsEffectWhenDestinyIsLessThanAbility() {
		var scn = StartWithEffectOnTable();
		PlayAlter(scn, "strong", 3);
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("effect"));
	}

	@Test
	public void AlterFailsWhenDestinyEqualsAbility() {
		var scn = StartWithEffectOnTable();
		PlayAlter(scn, "strong", 4);
		assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), scn.GetLSCard("effect")));
	}

	@Test
	public void AlterNeedsYourCharacterOnTable() {
		var scn = GetScenario();
		scn.StartGame();
		scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetLSCard("effect"));
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("opponent"));
		scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
		scn.SkipToDSTurn(Phase.CONTROL);
		assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("strong"));
		scn.SkipToDSTurn(Phase.CONTROL);
		assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
	}

	@Test
	public void AlterCancelsEffectBeingDeployed() {
		var scn = GetScenario();
		var effect = scn.GetLSCard("effect");
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("strong"));
		scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
		scn.MoveCardsToLSHand(effect);
		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSActivateForceCheat(3);
		scn.LSPlayCard(effect);
		if (scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation())) scn.LSChooseCard(scn.GetLSStartingLocation());
		scn.PassResponses("Force - Optional responses");
		scn.DSPlayCard(scn.GetDSCard("alter"));
		scn.DSChooseCard(scn.GetDSCard("strong"));
		scn.PrepareDSDestiny(3);
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_LOST_PILE, effect);
	}

	@Test
	public void AlterCancelsSense() {
		//the first Alter is Sensed; the second one cancels that Sense, so the first still cancels the Effect
		var scn = StartWithEffectOnTable();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("opponent"));
		scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.DSPlayCard(scn.GetDSCard("alter"));
		scn.DSChooseCard(scn.GetLSCard("effect"));
		scn.DSChooseCard(scn.GetDSCard("strong"));
		scn.LSPlayCard(scn.GetLSCard("sense"));
		if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("opponent"))) scn.LSChooseCard(scn.GetLSCard("opponent"));
		assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("alter2")));
		scn.DSPlayCard(scn.GetDSCard("alter2"));
		scn.PrepareDSDestiny(3);
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("effect"));
	}
}
