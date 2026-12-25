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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_079_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("rifle", "2_79");
					put("named", "1_19");
					put("named2", "1_22");
					put("other", "1_28");
					put("droid", "2_14");
				}},
				new HashMap<>() {{
					put("target", "6_109");
					put("creature", "7_215");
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
	public void LukesHuntingRifleStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("rifle").getBlueprint();
		assertEquals("Luke's Hunting Rifle", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(5, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.WEAPON);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.WEAPON);
			add(Icon.A_NEW_HOPE);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.RIFLE);
		}});
		assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
		assertEquals(Rarity.U1, card.getRarity());
	}

	private int DeployCost(String character) {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(character), scn.GetLSCard("droid"));
		scn.MoveCardsToLSHand(scn.GetLSCard("rifle"));
		scn.SkipToLSTurn();
		scn.LSActivateForceCheat(4);
		scn.SkipToPhase(Phase.DEPLOY);
		int force = scn.GetLSForcePileCount();
		scn.LSDeployCard(scn.GetLSCard("rifle"));
		assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("droid")));
		scn.LSChooseCard(scn.GetLSCard(character));
		scn.PassAllResponses();
		assertTrue(scn.IsAttachedTo(scn.GetLSCard(character), scn.GetLSCard("rifle")));
		return force - scn.GetLSForcePileCount();
	}

	@Test
	public void LukesHuntingRifleDeploysForOneForceOnNamedCharactersAndThreeOnOthers() {
		assertEquals(1, DeployCost("named"));
		assertEquals(1, DeployCost("named2"));
		assertEquals(3, DeployCost("other"));
	}

	private boolean HitsCharacter(int destiny) {
		//the target has ability 4 and so defense value 4
		var scn = GetScenario();
		var site = scn.GetLSStartingLocation();
		var target = scn.GetDSCard("target");
		scn.StartGame();
		scn.MoveCardsToLocation(site, scn.GetLSCard("other"), target);
		scn.AttachCardsTo(scn.GetLSCard("other"), scn.GetLSCard("rifle"));
		scn.SkipToLSTurn();
		scn.LSActivateForceCheat(4);
		scn.SkipToPhase(Phase.BATTLE);
		scn.LSInitiateBattle(site);
		scn.PassAllResponses();
		assertTrue(scn.AwaitingLSWeaponsSegmentActions());
		assertEquals(4, scn.GetDefense(target));
		int force = scn.GetLSForcePileCount();
		scn.LSUseCardAction(scn.GetLSCard("rifle"));
		if (scn.LSHasCardChoiceAvailable(target)) scn.LSChooseCard(target);
		scn.PrepareLSDestiny(destiny);
		scn.PassAllResponses();
		assertEquals(force - 1, scn.GetLSForcePileCount());
		return target.isHit();
	}

	@Test
	public void LukesHuntingRifleSubtractsOneAgainstCharacter() {
		//6 - 1 = 5 is more than 4; 5 - 1 = 4 is not
		assertTrue(HitsCharacter(6));
		assertFalse(HitsCharacter(5));
	}

	private boolean HitsCreature(int destiny) {
		var scn = GetScenario();
		var creature = scn.GetDSCard("creature");
		scn.StartGame();
		scn.SkipToLSTurn(Phase.CONTROL);
		scn.LSActivateForceCheat(4);
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("other"), creature);
		scn.AttachCardsTo(scn.GetLSCard("other"), scn.GetLSCard("rifle"));
		scn.SkipToPhase(Phase.BATTLE);
		scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate attack");
		scn.PassAllResponses();
		assertEquals(4, scn.GetDefense(creature));
		scn.LSUseCardAction(scn.GetLSCard("rifle"));
		if (scn.LSHasCardChoiceAvailable(creature)) scn.LSChooseCard(creature);
		scn.PrepareLSDestiny(destiny);
		scn.PassAllResponses();
		return creature.isHit() || creature.getZone() == Zone.TOP_OF_LOST_PILE;
	}

	@Test
	public void LukesHuntingRifleAddsTwoAgainstCreature() {
		assertTrue(HitsCreature(3));
		assertFalse(HitsCreature(2));
	}
}
