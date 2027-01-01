package com.gempukku.swccgo.cards.set12.light;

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

public class Card_12_054_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("alter", "12_54");
					put("alter2", "12_54");
					put("strong", "1_19");
					put("weak", "1_28");
				}},
				new HashMap<>() {{
					put("effect", "1_227");
					put("sense", "1_267");
					put("opponent", "6_109");
					put("political", "12_137");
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
		var card = scn.GetLSCard("alter").getBlueprint();
		assertEquals("Alter", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(4, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.LOST, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.INTERRUPT);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.INTERRUPT);
			add(Icon.CORUSCANT);
			add(Icon.EPISODE_I);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>());
		assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
		assertEquals(Rarity.U, card.getRarity());
	}

	private VirtualTableScenario StartWithEffectOnTable() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("strong"), scn.GetLSCard("weak"));
		scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("effect"));
		scn.MoveCardsToLSHand(scn.GetLSCard("alter"), scn.GetLSCard("alter2"));
		return scn;
	}

	private void PlayAlter(VirtualTableScenario scn, String character, int destiny) {
		scn.SkipToLSTurn(Phase.CONTROL);
		scn.LSPlayCard(scn.GetLSCard("alter"));
		scn.LSChooseCard(scn.GetDSCard("effect"));
		assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("strong")));
		assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("weak")));
		scn.LSChooseCard(scn.GetLSCard(character));
		scn.PrepareLSDestiny(destiny);
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("alter"));
	}

	@Test
	public void AlterCancelsEffectWhenDestinyIsLessThanAbility() {
		var scn = StartWithEffectOnTable();
		PlayAlter(scn, "strong", 3);
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("effect"));
	}

	@Test
	public void AlterFailsWhenDestinyEqualsAbility() {
		var scn = StartWithEffectOnTable();
		PlayAlter(scn, "strong", 4);
		assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetDSCard("effect")));
	}

	@Test
	public void AlterUsesAbilityOfTheChosenCharacter() {
		var scn = StartWithEffectOnTable();
		PlayAlter(scn, "weak", 3);
		assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetDSCard("effect")));
	}

	@Test
	public void AlterCancelsPoliticalEffect() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("strong"));
		scn.MoveCardsToDSSideOfTable(scn.GetDSCard("political"));
		scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
		scn.SkipToLSTurn(Phase.CONTROL);
		scn.LSPlayCard(scn.GetLSCard("alter"));
		scn.LSChooseCard(scn.GetDSCard("political"));
		scn.LSChooseCard(scn.GetLSCard("strong"));
		scn.PrepareLSDestiny(3);
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("political"));
	}

	@Test
	public void AlterNeedsYourCharacterOnTable() {
		var scn = GetScenario();
		scn.StartGame();
		scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("effect"));
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("opponent"));
		scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
		scn.SkipToLSTurn(Phase.CONTROL);
		assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("strong"));
		scn.SkipToLSTurn(Phase.CONTROL);
		assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
	}

	@Test
	public void AlterCancelsEffectBeingDeployed() {
		var scn = GetScenario();
		var effect = scn.GetDSCard("effect");
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("strong"));
		scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
		scn.MoveCardsToDSHand(effect);
		scn.SkipToDSTurn(Phase.DEPLOY);
		scn.DSActivateForceCheat(3);
		scn.DSPlayCard(effect);
		if (scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation())) scn.DSChooseCard(scn.GetDSStartingLocation());
		scn.PassResponses("Force - Optional responses");
		scn.LSPlayCard(scn.GetLSCard("alter"));
		scn.LSChooseCard(scn.GetLSCard("strong"));
		scn.PrepareLSDestiny(3);
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_LOST_PILE, effect);
	}

	@Test
	public void AlterCancelsSense() {
		//the first Alter is Sensed; the second one cancels that Sense, so the first still cancels the Effect
		var scn = StartWithEffectOnTable();
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("opponent"));
		scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
		scn.SkipToLSTurn(Phase.CONTROL);
		scn.LSPlayCard(scn.GetLSCard("alter"));
		scn.LSChooseCard(scn.GetDSCard("effect"));
		scn.LSChooseCard(scn.GetLSCard("strong"));
		scn.DSPlayCard(scn.GetDSCard("sense"));
		if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("opponent"))) scn.DSChooseCard(scn.GetDSCard("opponent"));
		assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("alter2")));
		scn.LSPlayCard(scn.GetLSCard("alter2"));
		scn.PrepareLSDestiny(3);
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("effect"));
	}
}
